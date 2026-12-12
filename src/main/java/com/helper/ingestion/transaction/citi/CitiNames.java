package com.helper.ingestion.transaction.citi;

import java.util.List;

/**
 * Literal labels in the supported Citi Hong Kong Transaction Activities layouts.
 *
 * <p>These are source-document labels, not provider-neutral savings fields.</p>
 */
public final class CitiNames {
    private CitiNames() {
    }

    /** Supported Transaction Activities table identities and headings. */
    public static final class Tables {
        public static final String TRANSACTION_ACTIVITIES = "Transaction Activities";
        public static final String INTEREST_BOOSTER = "Citi Interest Booster Transaction Activities";
        public static final String TIME_DEPOSIT = "Citi Time Deposit Transaction Activities";
        public static final String SAVINGS_INTEREST = "Citi Savings Interest";

        private Tables() {
        }
    }

    /** Provider-neutral columns for Citi interest facts selected from transaction tables. */
    public static final class SavingsInterestColumns {
        public static final String CREDIT_DATE = "creditDate";
        public static final String AMOUNT = "amount";
        public static final String CURRENCY_CODE = "currencyCode";
        public static final String INTEREST_TYPE = "interestType";
        public static final List<String> ALL = List.of(CREDIT_DATE, AMOUNT, CURRENCY_CODE, INTEREST_TYPE);

        private SavingsInterestColumns() {
        }
    }

    /** Raw headings printed for a Citi Interest Booster Transaction Activities table. */
    public static final class InterestBoosterColumns {
        public static final String TRANSACTION_DATE = "Transaction Date";
        public static final String VALUE_DATE = "Value Date";
        public static final String DESCRIPTION = "Description";
        public static final String REFERENCE = "Reference";
        public static final String WITHDRAWAL = "Withdrawal";
        public static final String DEPOSIT = "Deposit";
        public static final String BALANCE = "Balance";
        public static final List<String> ALL = List.of(
                TRANSACTION_DATE,
                VALUE_DATE,
                DESCRIPTION,
                REFERENCE,
                WITHDRAWAL,
                DEPOSIT,
                BALANCE);

        private InterestBoosterColumns() {
        }
    }

    /** Raw headings printed for a Citi Time Deposit Transaction Activities table. */
    public static final class TimeDepositColumns {
        public static final String CURRENCY = "C.C.Y";
        public static final String DEPOSIT_NUMBER = "Deposit No.";
        public static final String VALUE_DATE = "Value Date";
        public static final String DEPOSIT_AMOUNT = "Deposit Amount";
        public static final String AMOUNT_WITHDRAWN = "Amount Withdrawn";
        public static final String INTEREST = "Interest";
        public static final String REMARKS = "Remarks";
        public static final List<String> ALL = List.of(
                CURRENCY,
                DEPOSIT_NUMBER,
                VALUE_DATE,
                DEPOSIT_AMOUNT,
                AMOUNT_WITHDRAWN,
                INTEREST,
                REMARKS);

        private TimeDepositColumns() {
        }
    }
}
