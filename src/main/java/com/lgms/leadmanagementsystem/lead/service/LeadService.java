package com.lgms.leadmanagementsystem.lead.service;

import com.lgms.leadmanagementsystem.lead.dao.*;
import com.lgms.leadmanagementsystem.lead.dto.AgentPerformance;
import com.lgms.leadmanagementsystem.lead.dto.DashboardStats;
import com.lgms.leadmanagementsystem.lead.model.Lead;
import com.lgms.leadmanagementsystem.lead.model.LeadActivityLog;
import com.lgms.leadmanagementsystem.user.dao.UserDao;
import com.lgms.leadmanagementsystem.user.model.User;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@AllArgsConstructor
public class LeadService {

    private final LeadDao leadDao;
    private final CategoryDao categoryDao;
    private final CountryDao countryDao;
    private final UserDao userDao;
    private final LeadAssignmentDao assignmentDao;
    private final LeadActivityLogDao activityLogDao;


    public Lead create(Lead lead) {
        if (lead.getCategoryId() != null && categoryDao.findById(lead.getCategoryId()).isEmpty()) {
            throw new IllegalArgumentException("Category not found with id: " + lead.getCategoryId());
        }

        if (lead.getCountryId() != null && countryDao.findById(lead.getCountryId()).isEmpty()) {
            throw new IllegalArgumentException("Country not found with id: " + lead.getCountryId());
        }

        List<Lead> duplicates = leadDao.findPotentialDuplicates(
                lead.getPhone(), lead.getEmail(), lead.getBusinessName(), lead.getCity());

        if (lead.getStatus() == null) {
            lead.setStatus(duplicates.isEmpty() ? Lead.Status.NEW : Lead.Status.DUPLICATE);
        }

        LocalDateTime now = LocalDateTime.now();
        lead.setCreatedAt(now);
        lead.setUpdatedAt(now);

        Lead saved = leadDao.save(lead);
        activityLogDao.log(saved.getId(), getCurrentUserId(), "CREATED", "Lead created");

        return saved;
    }

    public List<LeadActivityLog> getActivityLog(Long leadId) {
        return activityLogDao.findByLeadId(leadId);
    }

    public List<Lead> checkDuplicates(String phone, String email, String businessName, String city) {
        return leadDao.findPotentialDuplicates(phone, email, businessName, city);
    }

    public List<Lead> getAll() {
        return leadDao.findAll();
    }

    public Lead getById(Long id) {
        return leadDao.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Lead not found with id: " + id));
    }

    public void addNote(Long leadId, String note) {
        getById(leadId);
        activityLogDao.log(leadId, getCurrentUserId(), "NOTE", note);
    }

    public Lead update(Long id, Lead updatedLead) {
        Lead existing = getById(id);

        if (updatedLead.getCategoryId() != null && categoryDao.findById(updatedLead.getCategoryId()).isEmpty()) {
            throw new IllegalArgumentException("Category not found with id: " + updatedLead.getCategoryId());
        }

        if (updatedLead.getCountryId() != null && countryDao.findById(updatedLead.getCountryId()).isEmpty()) {
            throw new IllegalArgumentException("Country not found with id: " + updatedLead.getCountryId());
        }

        existing.setBusinessName(updatedLead.getBusinessName());
        existing.setCategoryId(updatedLead.getCategoryId());
        existing.setCountryId(updatedLead.getCountryId());
        existing.setCity(updatedLead.getCity());
        existing.setAddress(updatedLead.getAddress());
        existing.setPhone(updatedLead.getPhone());
        existing.setEmail(updatedLead.getEmail());
        existing.setWebsite(updatedLead.getWebsite());
        existing.setLinkedinUrl(updatedLead.getLinkedinUrl());
        existing.setMapsUrl(updatedLead.getMapsUrl());
        existing.setRating(updatedLead.getRating());
        existing.setReviewsCount(updatedLead.getReviewsCount());
        existing.setSource(updatedLead.getSource());
        existing.setStatus(updatedLead.getStatus());
        existing.setAssignedTo(updatedLead.getAssignedTo());
        existing.setNotes(updatedLead.getNotes());
        existing.setTags(updatedLead.getTags());
        existing.setUpdatedAt(LocalDateTime.now());
        existing.setMarketingJobTitle(updatedLead.getMarketingJobTitle());
        existing.setMarketingEmail(updatedLead.getMarketingEmail());
        existing.setMarketingLinkedinUrl(updatedLead.getMarketingLinkedinUrl());

        leadDao.update(existing);
        return existing;
    }

    public Lead changeStatus(Long id, Lead.Status newStatus) {
        Lead lead = getById(id);
        String oldStatus = lead.getStatus().name();
        lead.setStatus(newStatus);
        lead.setUpdatedAt(LocalDateTime.now());
        leadDao.update(lead);
        activityLogDao.log(id, getCurrentUserId(), "STATUS_CHANGED", oldStatus + " → " + newStatus);
        return lead;
    }

    public Lead assignTo(Long id, Long userId) {
        Lead lead = getById(id);

        if (userDao.findById(userId).isEmpty()) {
            throw new IllegalArgumentException("User not found with id: " + userId);
        }

        lead.setAssignedTo(userId);
        lead.setUpdatedAt(LocalDateTime.now());
        leadDao.update(lead);
        activityLogDao.log(id, getCurrentUserId(), "ASSIGNED", "Assigned to " + getUserName(userId));
        return lead;
    }
    public List<Lead> search(Long categoryId, Long countryId, String city, Lead.Status status,
                             Lead.Source source, Long assignedTo, LocalDateTime dateFrom,
                             LocalDateTime dateTo, String searchText) {
        return leadDao.search(categoryId, countryId, city, status, source, assignedTo, dateFrom, dateTo, searchText);
    }
    private Long getCurrentUserId() {
        String email = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication().getName();
        return userDao.findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found"))
                .getId();
    }
    public void delete(Long id) {
        getById(id);
        activityLogDao.log(id, getCurrentUserId(), "DELETED", "Lead deleted");
        leadDao.deleteById(id);
    }
    public DashboardStats getDashboardStats() {
        return new DashboardStats(
                leadDao.countTotal(),
                leadDao.countByStatus(),
                leadDao.countByCategory(),
                leadDao.countByCountry(),
                leadDao.countBySource()
        );
    }
    public List<Lead> assignBulk(List<Long> leadIds, Long userId) {
        if (userDao.findById(userId).isEmpty()) {
            throw new IllegalArgumentException("User not found with id: " + userId);
        }

        List<Lead> updated = new java.util.ArrayList<>();
        for (Long leadId : leadIds) {
            Lead lead = getById(leadId);
            lead.setAssignedTo(userId);
            lead.setUpdatedAt(LocalDateTime.now());
            leadDao.update(lead);
            activityLogDao.log(leadId, getCurrentUserId(), "ASSIGNED", "Bulk assigned to " + getUserName(userId));
            updated.add(lead);
        }
        return updated;
    }

    public List<Lead> assignBulkByFilter(Long categoryId, Long countryId, String city, Lead.Status status,
                                         Lead.Source source, LocalDateTime dateFrom, LocalDateTime dateTo,
                                         String searchText, Long userId) {

        if (userDao.findById(userId).isEmpty()) {
            throw new IllegalArgumentException("User not found with id: " + userId);
        }

        List<Lead> matching = leadDao.search(categoryId, countryId, city, status, source, null, dateFrom, dateTo, searchText);

        for (Lead lead : matching) {
            lead.setAssignedTo(userId);
            lead.setUpdatedAt(LocalDateTime.now());
            leadDao.update(lead);
            activityLogDao.log(lead.getId(), getCurrentUserId(), "ASSIGNED", "Bulk assigned (by filter) to " + getUserName(userId));
        }

        return matching;
    }

    public List<AgentPerformance> getAgentPerformanceReport() {
        List<Map<String, Object>> rows = leadDao.agentPerformanceReport();
        List<AgentPerformance> report = new java.util.ArrayList<>();

        for (Map<String, Object> row : rows) {
            report.add(new AgentPerformance(
                    ((Number) row.get("user_id")).longValue(),
                    (String) row.get("user_name"),
                    ((Number) row.get("total_assigned")).intValue(),
                    ((Number) row.get("contacted")).intValue(),
                    ((Number) row.get("qualified")).intValue(),
                    ((Number) row.get("converted")).intValue(),
                    ((Number) row.get("rejected")).intValue()
            ));
        }

        return report;
    }

    public List<Lead> getVisibleLeads() {
        if (isCurrentUserAgent()) {
            List<Long> leadIds = assignmentDao.getAssignedLeadIds(getCurrentUserId());
            return leadIds.stream().map(this::getById).toList();
        }
        return leadDao.findAll();
    }

    public List<Lead> searchVisible(Long categoryId, Long countryId, String city, Lead.Status status,
                                    Lead.Source source, Long assignedTo, LocalDateTime dateFrom,
                                    LocalDateTime dateTo, String searchText) {

        List<Lead> results = leadDao.search(categoryId, countryId, city, status, source, assignedTo, dateFrom, dateTo, searchText);

        if (isCurrentUserAgent()) {
            List<Long> visibleIds = assignmentDao.getAssignedLeadIds(getCurrentUserId());
            return results.stream().filter(l -> visibleIds.contains(l.getId())).toList();
        }

        return results;
    }

    private boolean isCurrentUserAgent() {
        return org.springframework.security.core.context.SecurityContextHolder.getContext()
                .getAuthentication().getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_AGENT"));
    }

    public Lead assignMultiple(Long leadId, List<Long> userIds) {
        Lead lead = getById(leadId);
        for (Long userId : userIds) {
            if (userDao.findById(userId).isEmpty()) {
                throw new IllegalArgumentException("User not found with id: " + userId);
            }
            assignmentDao.assign(leadId, userId);
            activityLogDao.log(leadId, getCurrentUserId(), "ASSIGNED", "Assigned to " + getUserName(userId));
        }
        return lead;
    }

    public void unassignUser(Long leadId, Long userId) {
        assignmentDao.unassign(leadId, userId);
        activityLogDao.log(leadId, getCurrentUserId(), "UNASSIGNED", "Removed " + getUserName(userId));
    }

    public List<Long> getAssignedUsers(Long leadId) {
        return assignmentDao.getAssignedUserIds(leadId);
    }

    private String getUserName(Long userId) {
        return userDao.findById(userId).map(User::getName).orElse("User #" + userId);
    }

    public List<Lead> getMyLeads() {
        Long myId = getCurrentUserId();
        List<Long> multiAssignedIds = assignmentDao.getAssignedLeadIds(myId);

        return leadDao.findAll().stream()
                .filter(l -> myId.equals(l.getAssignedTo()) || multiAssignedIds.contains(l.getId()))
                .toList();
    }
}