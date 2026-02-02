package com.factory.backend_assignment.dto;

import java.util.List;

public class BatchSummary {
    private int accepted;
    private int deduped;
    private int updated;
    private int rejected;
    private List<RejectionDetail> rejections;

    public BatchSummary() {}

    public BatchSummary(int accepted, int deduped, int updated, int rejected, List<RejectionDetail> rejections) {
        this.accepted = accepted;
        this.deduped = deduped;
        this.updated = updated;
        this.rejected = rejected;
        this.rejections = rejections;
    }

    public int getAccepted() { return accepted; }
    public int getDeduped() { return deduped; }
    public int getUpdated() { return updated; }
    public int getRejected() { return rejected; }
    public List<RejectionDetail> getRejections() { return rejections; }

    public static class RejectionDetail {
        private String eventId;
        private String reason;

        public RejectionDetail() {}

        public RejectionDetail(String eventId, String reason) {
            this.eventId = eventId;
            this.reason = reason;
        }

        public String getEventId() { return eventId; }
        public String getReason() { return reason; }
    }
}