package com.lgms.leadmanagementsystem.lead.dao;

import com.lgms.leadmanagementsystem.lead.model.Lead;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.*;

@Repository
public class LeadDao {

    private final JdbcTemplate jdbcTemplate;

    public LeadDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<Lead> LEAD_ROW_MAPPER = (rs, rowNum) -> new Lead(
            rs.getLong("id"),
            rs.getString("business_name"),
            rs.getObject("category_id", Long.class),
            rs.getObject("country_id", Long.class),
            rs.getString("city"),
            rs.getString("address"),
            rs.getString("phone"),
            rs.getString("email"),
            rs.getString("website"),
            rs.getString("linkedin_url"),
            rs.getString("maps_url"),
            rs.getString("contact_name"),
            rs.getString("contact_position"),
            rs.getString("contact_linkedin_url"),
            rs.getString("marketing_job_title"),
            rs.getString("marketing_email"),
            rs.getString("marketing_linkedin_url"),
            rs.getBigDecimal("rating"),
            rs.getObject("reviews_count", Integer.class),
            Lead.Source.valueOf(rs.getString("source")),
            Lead.Status.valueOf(rs.getString("status")),
            rs.getObject("assigned_to", Long.class),
            rs.getString("notes"),
            rs.getString("tags"),
            rs.getTimestamp("created_at").toLocalDateTime(),
            rs.getTimestamp("updated_at").toLocalDateTime()
    );

    private static final String BASE_SELECT =
            "SELECT id, business_name, category_id, country_id, city, address, phone, email, website, " +
                    "linkedin_url, maps_url, contact_name, contact_position, contact_linkedin_url, " +
                    "marketing_job_title, marketing_email, marketing_linkedin_url, " +
                    "rating, reviews_count, source, status, assigned_to, notes, tags, created_at, updated_at FROM leads";

    public List<Lead> findAll() {
        return jdbcTemplate.query(BASE_SELECT + " ORDER BY created_at DESC", LEAD_ROW_MAPPER);
    }

    public Optional<Lead> findById(Long id) {
        List<Lead> results = jdbcTemplate.query(BASE_SELECT + " WHERE id = ?", LEAD_ROW_MAPPER, id);
        return results.stream().findFirst();
    }

    public Lead save(Lead lead) {

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {

            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO leads (business_name, category_id, country_id, city, address, phone, email, " +
                            "website, linkedin_url, maps_url, contact_name, contact_position, contact_linkedin_url, " +
                            "marketing_job_title, marketing_email, marketing_linkedin_url, rating, " +
                            "reviews_count, source, status, assigned_to, notes, tags, created_at, updated_at) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                    new String[]{"id"}
            );

            ps.setString(1, lead.getBusinessName());
            setNullableLong(ps, 2, lead.getCategoryId());
            setNullableLong(ps, 3, lead.getCountryId());
            ps.setString(4, lead.getCity());
            ps.setString(5, lead.getAddress());
            ps.setString(6, lead.getPhone());
            ps.setString(7, lead.getEmail());
            ps.setString(8, lead.getWebsite());
            ps.setString(9, lead.getLinkedinUrl());
            ps.setString(10, lead.getMapsUrl());
            ps.setString(11, lead.getContactName());
            ps.setString(12, lead.getContactPosition());
            ps.setString(13, lead.getContactLinkedinUrl());
            ps.setString(14, lead.getMarketingJobTitle());
            ps.setString(15, lead.getMarketingEmail());
            ps.setString(16, lead.getMarketingLinkedinUrl());
            ps.setBigDecimal(17, lead.getRating());
            setNullableInt(ps, 18, lead.getReviewsCount());
            ps.setString(19, lead.getSource().name());
            ps.setString(20, lead.getStatus().name());
            setNullableLong(ps, 21, lead.getAssignedTo());
            ps.setString(22, lead.getNotes());
            ps.setString(23, lead.getTags());
            ps.setObject(24, lead.getCreatedAt());
            ps.setObject(25, lead.getUpdatedAt());

            return ps;
        }, keyHolder);

        lead.setId(keyHolder.getKey().longValue());
        return lead;
    }

    public int update(Lead lead) {

        String sql = "UPDATE leads SET business_name = ?, category_id = ?, country_id = ?, city = ?, " +
                "address = ?, phone = ?, email = ?, website = ?, linkedin_url = ?, maps_url = ?, " +
                "contact_name = ?, contact_position = ?, contact_linkedin_url = ?, " +
                "marketing_job_title = ?, marketing_email = ?, marketing_linkedin_url = ?, rating = ?, " +
                "reviews_count = ?, source = ?, status = ?, assigned_to = ?, notes = ?, tags = ?, updated_at = ? " +
                "WHERE id = ?";

        return jdbcTemplate.update(
                sql,
                lead.getBusinessName(),
                lead.getCategoryId(),
                lead.getCountryId(),
                lead.getCity(),
                lead.getAddress(),
                lead.getPhone(),
                lead.getEmail(),
                lead.getWebsite(),
                lead.getLinkedinUrl(),
                lead.getMapsUrl(),
                lead.getContactName(),
                lead.getContactPosition(),
                lead.getContactLinkedinUrl(),
                lead.getMarketingJobTitle(),
                lead.getMarketingEmail(),
                lead.getMarketingLinkedinUrl(),
                lead.getRating(),
                lead.getReviewsCount(),
                lead.getSource().name(),
                lead.getStatus().name(),
                lead.getAssignedTo(),
                lead.getNotes(),
                lead.getTags(),
                lead.getUpdatedAt(),
                lead.getId()
        );
    }

    public int deleteById(Long id) {
        return jdbcTemplate.update("DELETE FROM leads WHERE id = ?", id);
    }

    private void setNullableLong(PreparedStatement ps, int index, Long value) throws java.sql.SQLException {
        if (value != null) {
            ps.setLong(index, value);
        } else {
            ps.setNull(index, Types.BIGINT);
        }
    }

    private void setNullableInt(PreparedStatement ps, int index, Integer value) throws java.sql.SQLException {
        if (value != null) {
            ps.setInt(index, value);
        } else {
            ps.setNull(index, Types.INTEGER);
        }
    }

    public List<Lead> search(Long categoryId, Long countryId, String city, Lead.Status status,
                             Lead.Source source, Long assignedTo, LocalDateTime dateFrom,
                             LocalDateTime dateTo, String searchText) {

        StringBuilder sql = new StringBuilder(BASE_SELECT + " WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (categoryId != null) {
            sql.append(" AND category_id = ?");
            params.add(categoryId);
        }
        if (countryId != null) {
            sql.append(" AND country_id = ?");
            params.add(countryId);
        }
        if (city != null && !city.isBlank()) {
            sql.append(" AND LOWER(city) = LOWER(?)");
            params.add(city);
        }
        if (status != null) {
            sql.append(" AND status = ?");
            params.add(status.name());
        }
        if (source != null) {
            sql.append(" AND source = ?");
            params.add(source.name());
        }
        if (assignedTo != null) {
            sql.append(" AND assigned_to = ?");
            params.add(assignedTo);
        }
        if (dateFrom != null) {
            sql.append(" AND created_at >= ?");
            params.add(dateFrom);
        }
        if (dateTo != null) {
            sql.append(" AND created_at <= ?");
            params.add(dateTo);
        }
        if (searchText != null && !searchText.isBlank()) {
            sql.append(" AND (LOWER(business_name) LIKE LOWER(?) OR LOWER(email) LIKE LOWER(?) OR phone LIKE ?)");
            String pattern = "%" + searchText + "%";
            params.add(pattern);
            params.add(pattern);
            params.add(pattern);
        }

        sql.append(" ORDER BY created_at DESC");

        return jdbcTemplate.query(sql.toString(), LEAD_ROW_MAPPER, params.toArray());
    }

    public List<Lead> findPotentialDuplicates(String phone, String email, String businessName, String city) {
        StringBuilder sql = new StringBuilder(BASE_SELECT + " WHERE 1=0");
        List<Object> params = new ArrayList<>();

        if (phone != null && !phone.isBlank()) {
            sql.append(" OR REPLACE(phone, ' ', '') = ?");
            params.add(phone.trim().replace(" ", ""));
        }
        if (email != null && !email.isBlank()) {
            sql.append(" OR LOWER(email) = LOWER(?)");
            params.add(email.trim());
        }
        if (businessName != null && !businessName.isBlank()) {
            if (city != null && !city.isBlank()) {
                sql.append(" OR (LOWER(business_name) = LOWER(?) AND LOWER(city) = LOWER(?))");
                params.add(businessName.trim());
                params.add(city.trim());
            } else {
                sql.append(" OR LOWER(business_name) = LOWER(?)");
                params.add(businessName.trim());
            }
        }

        return jdbcTemplate.query(sql.toString(), LEAD_ROW_MAPPER, params.toArray());
    }

    public Map<String, Integer> countByStatus() {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT status, COUNT(*) as count FROM leads GROUP BY status"
        );
        Map<String, Integer> result = new HashMap<>();
        for (Map<String, Object> row : rows) {
            result.put((String) row.get("status"), ((Number) row.get("count")).intValue());
        }
        return result;
    }

    public Map<String, Integer> countByCategory() {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT c.name as category, COUNT(*) as count FROM leads l " +
                        "JOIN categories c ON l.category_id = c.id GROUP BY c.name"
        );
        Map<String, Integer> result = new HashMap<>();
        for (Map<String, Object> row : rows) {
            result.put((String) row.get("category"), ((Number) row.get("count")).intValue());
        }
        return result;
    }

    public Map<String, Integer> countByCountry() {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT co.name as country, COUNT(*) as count FROM leads l " +
                        "JOIN countries co ON l.country_id = co.id GROUP BY co.name"
        );
        Map<String, Integer> result = new HashMap<>();
        for (Map<String, Object> row : rows) {
            result.put((String) row.get("country"), ((Number) row.get("count")).intValue());
        }
        return result;
    }

    public Map<String, Integer> countBySource() {
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT source, COUNT(*) as count FROM leads GROUP BY source"
        );
        Map<String, Integer> result = new HashMap<>();
        for (Map<String, Object> row : rows) {
            result.put((String) row.get("source"), ((Number) row.get("count")).intValue());
        }
        return result;
    }

    public int countTotal() {
        Integer count = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM leads", Integer.class);
        return count != null ? count : 0;
    }

    public List<Map<String, Object>> agentPerformanceReport() {
        return jdbcTemplate.queryForList(
                "SELECT u.id as user_id, u.name as user_name, " +
                        "COUNT(l.id) as total_assigned, " +
                        "SUM(CASE WHEN l.status = 'CONTACTED' THEN 1 ELSE 0 END) as contacted, " +
                        "SUM(CASE WHEN l.status = 'QUALIFIED' THEN 1 ELSE 0 END) as qualified, " +
                        "SUM(CASE WHEN l.status = 'CONVERTED' THEN 1 ELSE 0 END) as converted, " +
                        "SUM(CASE WHEN l.status = 'REJECTED' THEN 1 ELSE 0 END) as rejected " +
                        "FROM users u LEFT JOIN leads l ON l.assigned_to = u.id " +
                        "GROUP BY u.id, u.name ORDER BY converted DESC"
        );
    }
}