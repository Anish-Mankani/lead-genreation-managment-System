package com.lgms.leadmanagementsystem.lead.dao;

import com.lgms.leadmanagementsystem.lead.model.LeadActivityLog;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class LeadActivityLogDao {

    private final JdbcTemplate jdbcTemplate;

    public LeadActivityLogDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<LeadActivityLog> ROW_MAPPER = (rs, rowNum) -> new LeadActivityLog(
            rs.getLong("id"),
            rs.getLong("lead_id"),
            rs.getLong("user_id"),
            rs.getString("action"),
            rs.getString("notes"),
            rs.getTimestamp("timestamp").toLocalDateTime()
    );

    public void log(Long leadId, Long userId, String action, String notes) {
        jdbcTemplate.update(
                "INSERT INTO lead_activity_log (lead_id, user_id, action, notes, timestamp) VALUES (?, ?, ?, ?, ?)",
                leadId, userId, action, notes, java.time.LocalDateTime.now()
        );
    }

    public List<LeadActivityLog> findByLeadId(Long leadId) {
        return jdbcTemplate.query(
                "SELECT id, lead_id, user_id, action, notes, timestamp FROM lead_activity_log WHERE lead_id = ? ORDER BY timestamp DESC",
                ROW_MAPPER, leadId
        );
    }
}