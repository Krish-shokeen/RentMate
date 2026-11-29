package com.krish.rentmate.models;

import java.io.Serializable;

public class BlockedUser implements Serializable {
    private String blockedUid;
    private String blockedName;
    private long blockedAt;

    public BlockedUser() {
        this.blockedAt = System.currentTimeMillis();
    }

    public BlockedUser(String blockedUid, String blockedName) {
        this();
        this.blockedUid = blockedUid;
        this.blockedName = blockedName;
    }

    public String getBlockedUid() { return blockedUid; }
    public void setBlockedUid(String blockedUid) { this.blockedUid = blockedUid; }

    public String getBlockedName() { return blockedName; }
    public void setBlockedName(String blockedName) { this.blockedName = blockedName; }

    public long getBlockedAt() { return blockedAt; }
    public void setBlockedAt(long blockedAt) { this.blockedAt = blockedAt; }
}