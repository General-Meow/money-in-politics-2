package com.moneyinpolitics.webofpolitics.repository;

import java.util.List;
import java.math.BigDecimal;

/**
 * Repository: Donation data from PostgreSQL (transactional data)
 */
public interface DonationRepository {
    /**
     * Get top donors by amount for a politician
     */
    List<TopDonor> getTopDonorsForPolitician(String politicianId, int limit);
    
    /**
     * Get all donations for a politician (paginated)
     */
    List<DonationRecord> getAllDonationsForPolitician(String politicianId, 
                                                     int pageNum, int pageSize);
}

class TopDonor {
    private String donorId;
    private String donorName;
    private BigDecimal totalAmount;
    private java.time.LocalDate firstDonationDate;
    
    // Getters and setters
}

class DonationRecord {
    private String politicianId;
    private String donorId;
    private BigDecimal amount;
    private java.time.LocalDate dateReceived;
    
    // Getters and setters
}
