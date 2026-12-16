package com.helper.ingestion.transaction.hsbchk;

/** Literal labels in the supported HSBC Hong Kong statement layouts. */
public final class HsbcHkNames {
    private HsbcHkNames() {
    }

    /** Supported HSBC account-section labels. */
    public static final class AccountSections {
        public static final String HKD_SAVINGS = "HKD Savings";
        public static final String FOREIGN_CURRENCY_SAVINGS = "Foreign Currency Savings";
        public static final String TIME_DEPOSITS = "Time Deposits";

        private AccountSections() {
        }
    }

    /** Printed headings for supported HSBC Savings transaction-history tables. */
    public static final class TransactionColumns {
        public static final String CURRENCY = "CCY";
        public static final String DATE = "Date";
        public static final String DETAILS = "Transaction Details";
        public static final String DEPOSIT = "Deposit";
        public static final String WITHDRAWAL = "Withdrawal";
        public static final String BALANCE = "Balance";

        private TransactionColumns() {
        }
    }

    /** Columns in the HSBC Time Deposits summary table. */
    public static final class TimeDepositColumns {
        public static final String DEPOSIT_NUMBER = "Deposit No.";
        public static final String CURRENCY = "Currency";
        public static final String PRINCIPAL = "Principal Amount";
        public static final String INTEREST_RATE = "Interest";
        public static final String START_DATE = "Start Date";
        public static final String MATURITY_DATE = "Maturity Date";
        public static final String MATURITY_TOTAL = "Principal + Interest";
        public static final java.util.List<String> ALL = java.util.List.of(
                DEPOSIT_NUMBER, CURRENCY, PRINCIPAL, INTEREST_RATE,
                START_DATE, MATURITY_DATE, MATURITY_TOTAL);

        private TimeDepositColumns() {
        }
    }

    /** Normalized columns for posted HSBC savings-interest credits. */
    public static final class SavingsInterestColumns {
        public static final String CREDIT_DATE = "creditDate";
        public static final String AMOUNT = "amount";
        public static final String CURRENCY_CODE = "currencyCode";
        public static final java.util.List<String> ALL = java.util.List.of(CREDIT_DATE, AMOUNT, CURRENCY_CODE);

        private SavingsInterestColumns() {
        }
    }

    /** Literal transaction detail that identifies a savings-interest credit. */
    public static final String CREDIT_INTEREST = "CREDIT INTEREST";
}
