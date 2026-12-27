package com.moneyinpolitics.webofpolitics.dto;

import java.util.List;

/**
 * VotingComparison - comparison of voting patterns across politicians for an issue (Story 3.3)
 */
public class VotingComparison {
    private List<String> politicianIds;
    private String issueCategory;
    private List<IssueAgreement> agreements;

    public VotingComparison() {}

    public List<String> getPoliticianIds() { return politicianIds; }
    public void setPoliticianIds(List<String> politicianIds) { this.politicianIds = politicianIds; }
    public String getIssueCategory() { return issueCategory; }
    public void setIssueCategory(String issueCategory) { this.issueCategory = issueCategory; }
    public List<IssueAgreement> getAgreements() { return agreements; }
    public void setAgreements(List<IssueAgreement> agreements) { this.agreements = agreements; }

    /**
     * IssueAgreement - agreement percentage for one issue category
     */
    public static class IssueAgreement {
        private String issueCategory;
        private double agreementPercentage;

        public IssueAgreement() {}

        public String getIssueCategory() { return issueCategory; }
        public void setIssueCategory(String issueCategory) { this.issueCategory = issueCategory; }
        public double getAgreementPercentage() { return agreementPercentage; }
        public void setAgreementPercentage(double agreementPercentage) { this.agreementPercentage = agreementPercentage; }
    }
}
