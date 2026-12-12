package com.helper.ingestion.transaction.citi;

import com.helper.util.pdf.layout.PdfBodyAnchor;
import com.helper.util.pdf.layout.PdfTableColumnDefinition;
import com.helper.util.pdf.layout.PdfTableDefinition;
import java.util.List;

/** Static column layouts for the supported Citi Transaction Activities tables. */
public final class CitiTableLayouts {
    /** Supported Citi layouts, selected from the account heading above a table. */
    public enum Type {
        INTEREST_BOOSTER,
        TIME_DEPOSIT
    }

    private static final Layout INTEREST_BOOSTER = new Layout(
            CitiNames.Tables.INTEREST_BOOSTER,
            List.of(
                    left(CitiNames.InterestBoosterColumns.TRANSACTION_DATE, 45),
                    left(CitiNames.InterestBoosterColumns.VALUE_DATE, 96),
                    left(CitiNames.InterestBoosterColumns.DESCRIPTION, 145),
                    left(CitiNames.InterestBoosterColumns.REFERENCE, 258),
                    right(CitiNames.InterestBoosterColumns.WITHDRAWAL, 393),
                    right(CitiNames.InterestBoosterColumns.DEPOSIT, 463),
                    right(CitiNames.InterestBoosterColumns.BALANCE, 543)));
    private static final Layout TIME_DEPOSIT = new Layout(
            CitiNames.Tables.TIME_DEPOSIT,
            List.of(
                    left(CitiNames.TimeDepositColumns.CURRENCY, 45),
                    left(CitiNames.TimeDepositColumns.DEPOSIT_NUMBER, 76),
                    left(CitiNames.TimeDepositColumns.VALUE_DATE, 145),
                    right(CitiNames.TimeDepositColumns.DEPOSIT_AMOUNT, 282),
                    right(CitiNames.TimeDepositColumns.AMOUNT_WITHDRAWN, 367),
                    right(CitiNames.TimeDepositColumns.INTEREST, 452),
                    left(CitiNames.TimeDepositColumns.REMARKS, 460)));

    private CitiTableLayouts() {
    }

    /** Returns the fixed table name and column anchors for one supported Citi layout. */
    public static Layout forType(Type type) {
        return switch (type) {
            case INTEREST_BOOSTER -> INTEREST_BOOSTER;
            case TIME_DEPOSIT -> TIME_DEPOSIT;
        };
    }

    /** Static values used to construct the generic PDF table definition. */
    public record Layout(String tableName, List<PdfTableColumnDefinition> columns) {
        public Layout {
            columns = List.copyOf(columns);
        }

        public PdfTableDefinition definition(
                PdfTableDefinition.Region region,
                float anchorTolerance,
                float rowTolerance
        ) {
            return new PdfTableDefinition(tableName, region, columns, anchorTolerance, rowTolerance);
        }
    }

    private static PdfTableColumnDefinition left(String name, float x) {
        return new PdfTableColumnDefinition(name, x, PdfBodyAnchor.LEFT);
    }

    private static PdfTableColumnDefinition right(String name, float x) {
        return new PdfTableColumnDefinition(name, x, PdfBodyAnchor.RIGHT);
    }
}
