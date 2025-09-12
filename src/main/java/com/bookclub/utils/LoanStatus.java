package com.bookclub.utils;

import java.util.EnumSet;

// LoanStatus.java
public enum LoanStatus {
    REQUESTED, HANDED_OVER, RETURN_REQUESTED, RECEIVED, CANCELLED, DECLINED, EXPIRED;

    public static final EnumSet<LoanStatus> ACTIVE =
            EnumSet.of(REQUESTED, HANDED_OVER, RETURN_REQUESTED,RECEIVED);
}

