
package com.example.server.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.jdbc.core.JdbcTemplate;

import com.example.server.model.Material;
import com.example.server.model.SiteInspection;
import com.example.server.repository.MaterialRepository;
import com.example.server.repository.OrderRepository;
import com.example.server.repository.QuotationRepository;
import com.example.server.repository.SiteInspectionRepository;

@Service
public class MaterialService {

    private final MaterialRepository materialRepository;
    private final OrderRepository orders;
    private final QuotationRepository quotations;
    private final SiteInspectionRepository inspections;
    private final JdbcTemplate jdbcTemplate;

    private static final Pattern CODE_NUMBER_PATTERN =
            Pattern.compile("(\\d+)$");

    public MaterialService(
            MaterialRepository materialRepository,
            OrderRepository orders,
            QuotationRepository quotations,
            SiteInspectionRepository inspections,
            JdbcTemplate jdbcTemplate) {

        this.materialRepository = materialRepository;
        this.orders = orders;
        this.quotations = quotations;
        this.inspections = inspections;
        this.jdbcTemplate = jdbcTemplate;
    }

    // ==========================================
    // 1. GET ALL MATERIALS
    // ==========================================

    public List<Material> getMaterials() {

        List<Material> items = materialRepository.findAll();

        for (Material material : items) {

            List<SiteInspection> shortages =
                    inspections.findByMaterialIdAndStatus(
                            material.getId(), "Rejected")
                    .stream()
                    .filter(inspection ->
                            inspection.getRequestedQuantity() != null
                            && material.getAvailableQuantity()
                                    .compareTo(
                                            inspection.getRequestedQuantity()
                                    ) < 0)
                    .toList();

            material.setInspectionShortageCount(shortages.size());

            material.setInspectionShortageQuantity(
                    shortages.stream()
                            .map(SiteInspection::getRequestedQuantity)
                            .max(BigDecimal::compareTo)
                            .orElse(null)
            );

            material.setInspectionShortageReasons(
                    shortages.stream()
                            .map(inspection ->
                                    orders.findById(
                                            inspection.getOrderId()
                                    )
                                    .map(order ->
                                            order.getRejectionReason()
                                    )
                                    .orElse(null))
                            .filter(reason -> reason != null)
                            .distinct()
                            .toList()
            );
        }

        return items;
    }

    // ==========================================
    // 2. GET MATERIAL BY ID
    // ==========================================

    public Material getMaterial(Long id) {

        return materialRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Material was not found"
                        ));
    }

    // ==========================================
    // 3. CREATE MATERIAL
    // ==========================================

    @Transactional
    public Material createMaterial(Material material) {

        validate(material);

        if (material.getQuantity()
                .compareTo(new BigDecimal("30")) < 0) {

            throw new IllegalArgumentException(
                    "Initial stock quantity must be at least 30"
            );
        }

        normalize(material);

        // Generate a new material code number
        long number = allocateMaterialCodeNumber();

        // Temporary unique code
        material.setMaterialCode(
                "MAT - ID - PENDING-" + UUID.randomUUID()
        );

        // Save material
        Material saved = materialRepository.save(material);

        // Assign final material code
        saved.setMaterialCode("MAT - ID - " + number);

        return materialRepository.save(saved);
    }

    // ==========================================
    // 4. PREVIEW NEXT MATERIAL CODE
    // ==========================================

    @Transactional
    public String nextMaterialCode() {

        ensureMaterialCodeCounter();

        Long next = jdbcTemplate.queryForObject(
                "SELECT last_number + 1 " +
                "FROM material_code_counter WHERE id = 1",
                Long.class
        );

        if (next == null) {
            throw new IllegalStateException(
                    "Could not generate next material code"
            );
        }

        return "MAT - ID - " + next;
    }

    // ==========================================
    // 5. ALLOCATE MATERIAL CODE NUMBER
    // MYSQL FIX
    // ==========================================

    private long allocateMaterialCodeNumber() {

        ensureMaterialCodeCounter();

        // Lock counter row to prevent duplicate numbers
        Long current = jdbcTemplate.queryForObject(
                "SELECT last_number " +
                "FROM material_code_counter " +
                "WHERE id = 1 FOR UPDATE",
                Long.class
        );

        if (current == null) {
            throw new IllegalStateException(
                    "Material code counter not found"
            );
        }

        long next = Math.addExact(current, 1L);

        // MySQL-compatible UPDATE
        int updated = jdbcTemplate.update(
                "UPDATE material_code_counter " +
                "SET last_number = ? WHERE id = 1",
                next
        );

        if (updated != 1) {
            throw new IllegalStateException(
                    "Failed to update material code counter"
            );
        }

        return next;
    }

    // ==========================================
    // 6. INITIALIZE MATERIAL CODE COUNTER
    // MYSQL FIX
    // ==========================================

    private void ensureMaterialCodeCounter() {

        // Create counter table if it does not exist
        jdbcTemplate.execute(
                "CREATE TABLE IF NOT EXISTS " +
                "material_code_counter (" +
                "id INT PRIMARY KEY, " +
                "last_number BIGINT NOT NULL)"
        );

        long currentMaximum = materialRepository.findAll()
                .stream()
                .map(Material::getMaterialCode)
                .filter(code -> code != null)
                .map(CODE_NUMBER_PATTERN::matcher)
                .filter(Matcher::find)
                .mapToLong(matcher ->
                        Long.parseLong(matcher.group(1)))
                .max()
                .orElse(0L);

        // MySQL-compatible INSERT
        jdbcTemplate.update(
                "INSERT INTO material_code_counter " +
                "(id, last_number) VALUES (1, ?) " +
                "ON DUPLICATE KEY UPDATE " +
                "last_number = GREATEST(last_number, ?)",
                currentMaximum,
                currentMaximum
        );
    }

    // ==========================================
    // 7. UPDATE MATERIAL
    // ==========================================

    @Transactional
    public Material updateMaterial(Long id, Material request) {

        Material material =
                materialRepository.findByIdForUpdate(id)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Material was not found"
                                ));

        validate(request);

        if (request.getQuantity()
                .compareTo(material.getReservedQuantity()) < 0) {

            throw new IllegalArgumentException(
                    "Stock quantity cannot be lower than " +
                    "stock reserved for accepted quotations"
            );
        }

        material.setName(request.getName().trim());
        material.setPrice(request.getPrice());
        material.setQuantity(request.getQuantity());
        material.setUnit(request.getUnit().trim());
        material.setSupplier(
                blankToNull(request.getSupplier())
        );
        material.setBranch(request.getBranch().trim());

        return materialRepository.save(material);
    }

    // ==========================================
    // 8. DELETE MATERIAL
    // ==========================================

    @Transactional
    public void deleteMaterial(Long id) {

        Material material = getMaterial(id);

        if (orders.existsByMaterialId(id)
                || quotations.existsByMaterialId(id)) {

            throw new IllegalArgumentException(
                    "Materials used by orders or quotations " +
                    "cannot be removed"
            );
        }

        if (material.getReservedQuantity()
                .compareTo(BigDecimal.ZERO) > 0) {

            throw new IllegalArgumentException(
                    "This material has stock reserved " +
                    "for accepted quotations"
            );
        }

        materialRepository.delete(material);
    }

    // ==========================================
    // 9. VALIDATE MATERIAL
    // ==========================================

    private void validate(Material material) {

        if (material == null) {
            throw new IllegalArgumentException(
                    "Material data is required"
            );
        }

        if (material.getName() == null
                || material.getName().isBlank()) {

            throw new IllegalArgumentException(
                    "Material name is required"
            );
        }

        if (material.getPrice() == null
                || material.getPrice()
                        .compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Material price cannot be negative"
            );
        }

        if (material.getUnit() == null
                || material.getUnit().isBlank()) {

            throw new IllegalArgumentException(
                    "Unit is required"
            );
        }

        if (material.getBranch() == null
                || material.getBranch().isBlank()) {

            throw new IllegalArgumentException(
                    "Branch is required"
            );
        }

        if (material.getQuantity() == null
                || material.getQuantity()
                        .compareTo(BigDecimal.ZERO) < 0) {

            throw new IllegalArgumentException(
                    "Stock quantity cannot be negative"
            );
        }
    }

    // ==========================================
    // 10. NORMALIZE MATERIAL DATA
    // ==========================================

    private void normalize(Material material) {

        material.setName(material.getName().trim());
        material.setUnit(material.getUnit().trim());
        material.setSupplier(
                blankToNull(material.getSupplier())
        );
        material.setBranch(material.getBranch().trim());
    }

    // ==========================================
    // 11. CONVERT EMPTY TEXT TO NULL
    // ==========================================

    private String blankToNull(String value) {

        return value == null || value.isBlank()
                ? null
                : value.trim();
    }
}
