package com.helper.ingestion.transaction.hsbchk;

import com.helper.util.pdf.layout.PdfBodyAnchor;
import com.helper.util.pdf.layout.PdfTableColumnDefinition;
import com.helper.util.pdf.layout.PdfTableDefinition;
import com.helper.util.pdf.layout.PdfTextBox;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** HSBC table identities and column anchors derived from their printed headings. */
public final class HsbcHkTableLayouts {
    public enum Type {
        HKD_SAVINGS(HsbcHkNames.AccountSections.HKD_SAVINGS),
        FOREIGN_CURRENCY_SAVINGS(HsbcHkNames.AccountSections.FOREIGN_CURRENCY_SAVINGS),
        TIME_DEPOSIT(HsbcHkNames.AccountSections.TIME_DEPOSITS);

        private final String heading;

        Type(String heading) {
            this.heading = heading;
        }

        public String heading() {
            return heading;
        }

        public static Type fromHeading(String text) {
            for (Type type : values()) {
                if (type.heading.equals(text.trim())) {
                    return type;
                }
            }
            return null;
        }
    }

    private HsbcHkTableLayouts() {
    }

    public static PdfTableDefinition savingsDefinition(Type type, List<PdfTextBox> header,
            PdfTableDefinition.Region region, float anchorTolerance, float rowTolerance) {
        if (type == Type.TIME_DEPOSIT) {
            throw new IllegalArgumentException("time deposits are not a savings transaction layout");
        }
        List<PdfTableColumnDefinition> columns = new ArrayList<>();
        if (type == Type.FOREIGN_CURRENCY_SAVINGS) {
            columns.add(left(HsbcHkNames.TransactionColumns.CURRENCY, header));
        }
        columns.add(left(HsbcHkNames.TransactionColumns.DATE, header));
        columns.add(left(HsbcHkNames.TransactionColumns.DETAILS, header));
        for (String name : List.of(HsbcHkNames.TransactionColumns.DEPOSIT,
                HsbcHkNames.TransactionColumns.WITHDRAWAL,
                HsbcHkNames.TransactionColumns.BALANCE)) {
            columns.add(right(name, header));
        }
        return new PdfTableDefinition(type.heading(), region, columns, anchorTolerance, rowTolerance);
    }

    public static TimeDepositAnchors timeDepositAnchors(List<PdfTextBox> header,
            List<PdfTextBox> secondHeader) {
        return new TimeDepositAnchors(
                headingBox("Deposit", header).left(),
                headingBox(HsbcHkNames.TimeDepositColumns.CURRENCY, header).left(),
                headingBox(HsbcHkNames.TimeDepositColumns.PRINCIPAL, header).right(),
                headingBox(HsbcHkNames.TimeDepositColumns.INTEREST_RATE, header).right(),
                headingBox(HsbcHkNames.TimeDepositColumns.MATURITY_DATE, secondHeader).left(),
                headingBox(HsbcHkNames.TimeDepositColumns.MATURITY_TOTAL, header).right());
    }

    public record TimeDepositAnchors(float depositNumber, float currency, float principal,
            float interestRate, float date, float maturityTotal) {
    }

    private static PdfTableColumnDefinition left(String name, List<PdfTextBox> header) {
        return new PdfTableColumnDefinition(name, headingBox(name, header).left(), PdfBodyAnchor.LEFT);
    }

    private static PdfTableColumnDefinition right(String name, List<PdfTextBox> header) {
        return new PdfTableColumnDefinition(name, headingBox(name, header).right(), PdfBodyAnchor.RIGHT);
    }

    private static PdfTextBox headingBox(String name, List<PdfTextBox> boxes) {
        return Objects.requireNonNull(boxes, "boxes").stream()
                .filter(box -> name.equals(box.text().trim()))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("missing HSBC heading: " + name));
    }
}
