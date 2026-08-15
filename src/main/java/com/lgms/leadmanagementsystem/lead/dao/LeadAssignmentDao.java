package com.lgms.leadmanagementsystem.lead.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public class LeadAssignmentDao {

    private final JdbcTemplate jdbcTemplate;

    public LeadAssignmentDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void assign(Long leadId, Long userId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM lead_assignments WHERE lead_id = ? AND user_id = ?",
                Integer.class, leadId, userId
        );
        if (count != null && count > 0) return; // already assigned, skip

        jdbcTemplate.update(
                "INSERT INTO lead_assignments (lead_id, user_id, assigned_at) VALUES (?, ?, ?)",
                leadId, userId, LocalDateTime.now()
        );
    }

    public void unassign(Long leadId, Long userId) {
        jdbcTemplate.update("DELETE FROM lead_assignments WHERE lead_id = ? AND user_id = ?", leadId, userId);
    }

    public List<Long> getAssignedUserIds(Long leadId) {
        return jdbcTemplate.queryForList(
                "SELECT user_id FROM lead_assignments WHERE lead_id = ?", Long.class, leadId
        );
    }

    public List<Long> getAssignedLeadIds(Long userId) {
        return jdbcTemplate.queryForList(
                "SELECT lead_id FROM lead_assignments WHERE user_id = ?", Long.class, userId
        );
    }

    public boolean isAssigned(Long leadId, Long userId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM lead_assignments WHERE lead_id = ? AND user_id = ?",
                Integer.class, leadId, userId
        );
        return count != null && count > 0;
    }
}