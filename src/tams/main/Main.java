package tams.main;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Scanner;
import tams.abstracts.RegisteredTaxpayer;
import tams.abstracts.TaxParty;
import tams.corporatetaxpayer.CorporateTaxpayer;
import tams.exceptions.*;
import tams.individualtaxpayer.IndividualTaxpayer;
import tams.interfaces.Identifiable;
import tams.interfaces.Validatable;
import tams.penalty.Penalty;
import tams.revenueofficer.RevenueOfficer;
import tams.taxassessment.TaxAssessment;
import tams.taxclearance.TaxClearance;
import tams.taxdeclaration.TaxDeclaration;
import tams.taxobligation.TaxObligation;
import tams.taxpayment.TaxPayment;
import tams.taxrefund.TaxRefund;
import tams.taxtype.TaxType;

public class Main {
    static Scanner in = new Scanner(System.in);
    static String[] draft = null;

    static IndividualTaxpayer[] ind = new IndividualTaxpayer[100];
    static CorporateTaxpayer[] corp = new CorporateTaxpayer[100];
    static RevenueOfficer[] off = new RevenueOfficer[50];
    static TaxType[] types = new TaxType[20];
    static TaxObligation[] obls = new TaxObligation[200];
    static TaxDeclaration[] decls = new TaxDeclaration[200];
    static TaxAssessment[] asss = new TaxAssessment[200];
    static TaxPayment[] pays = new TaxPayment[300];
    static Penalty[] pens = new Penalty[100];
    static TaxRefund[] refs = new TaxRefund[100];
    static TaxClearance[] clrs = new TaxClearance[100];
    static int nInd, nCorp, nOff, nTypes, nObls, nDecls, nAsss, nPays, nPens, nRefs, nClrs, nAll;

    static String[] PARTY = {"Party ID [String]#text 4 30", "First name [String]#text 2 60", "Last name [String]#text 2 60",
        "Email [String]#email", "Phone [String]#phone", "Date of birth [LocalDate]#date"};
    static String[] REG = {"TIN [String]#digits 9", "Registration date [LocalDate]#date", "Status [String]#choice ACTIVE,SUSPENDED,CLOSED",
        "District [String]#text 2 60", "Sector [String]#text 2 60", "Tax office [String]#text 2 60"};

    public static void main(String[] args) {
        while (true) {
            printMenu();
            String c = in.nextLine().trim();
            if (c.equals("0")) {
                System.out.println("Goodbye.");
                break;
            }
            run(c);
        }
    }

    static void printMenu() {
        System.out.println();
        System.out.println("================ TAX ADMINISTRATION MANAGEMENT ================");
        System.out.println(" 1 Register Individual Taxpayer    12 Record Tax Payment");
        System.out.println(" 2 Register Corporate Taxpayer     13 Calculate / Record Penalty");
        System.out.println(" 3 Register Revenue Officer        14 Request / Approve Refund");
        System.out.println(" 4 Register Tax Type               15 Request / Issue Tax Clearance");
        System.out.println(" 5 Create Tax Obligation           16 Search Record by ID / TIN");
        System.out.println(" 6 File Tax Declaration            17 Update Eligible Record");
        System.out.println(" 7 Assess Declaration              18 View Taxpayer Statement");
        System.out.println(" 8 Confirm Assessment              19 View Outstanding Balances");
        System.out.println(" 9 View All Records                20 View Tax Reports");
        System.out.println("10 View Declaration History        21 Demonstrate Polymorphism");
        System.out.println("11 View Assessment History          0 Exit");
        System.out.print("Select option: ");
    }

    static void run(String c) {
        draft = null;
        while (true) {
            try {
                action(c);
                draft = null;
                return;
            } catch (RuntimeException e) {
                if (e.getMessage().equals("CANCEL")) {
                    System.out.println("Cancelled. Nothing was saved.");
                    draft = null;
                    return;
                }
                System.out.println("ERROR: " + e.getMessage());
                if (draft == null) return;
                System.out.print("Enter 1 to fix the form and retry, anything else to cancel: ");
                if (!in.nextLine().trim().equals("1")) {
                    draft = null;
                    return;
                }
            }
        }
    }

    static void action(String c) {
        switch (c) {
            case "1": regIndividual(); break;
            case "2": regCorporate(); break;
            case "3": regOfficer(); break;
            case "4": regType(); break;
            case "5": createObligation(); break;
            case "6": fileDeclaration(); break;
            case "7": assessDeclaration(); break;
            case "8": confirmAssessment(); break;
            case "9": viewAll(); break;
            case "10": declHistory(); break;
            case "11": assHistory(); break;
            case "12": recordPayment(); break;
            case "13": recordPenalty(); break;
            case "14": refund(); break;
            case "15": clearance(); break;
            case "16": search(); break;
            case "17": update(); break;
            case "18": statement(); break;
            case "19": outstanding(); break;
            case "20": reports(); break;
            case "21": polymorphism(); break;
            default: System.out.println("Unknown option. Choose 0-21.");
        }
    }

    static String[] cat(String[] a, String... b) {
        String[] r = new String[a.length + b.length];
        for (int i = 0; i < a.length; i++) r[i] = a[i];
        for (int i = 0; i < b.length; i++) r[a.length + i] = b[i];
        return r;
    }

    static boolean isDigits(String s) {
        if (s.length() == 0) return false;
        for (int i = 0; i < s.length(); i++) {
            if (s.charAt(i) < '0' || s.charAt(i) > '9') return false;
        }
        return true;
    }

    static boolean validDate(String s) {
        if (s.length() != 10 || s.charAt(4) != '-' || s.charAt(7) != '-') return false;
        String y = s.substring(0, 4), m = s.substring(5, 7), d = s.substring(8, 10);
        if (!isDigits(y) || !isDigits(m) || !isDigits(d)) return false;
        int mo = Integer.parseInt(m);
        if (mo < 1 || mo > 12 || Integer.parseInt(d) < 1) return false;
        return Integer.parseInt(d) <= LocalDate.of(Integer.parseInt(y), mo, 1).lengthOfMonth();
    }

    static boolean validMoney(String s) {
        int dot = s.indexOf('.');
        String whole = s;
        if (dot >= 0) {
            whole = s.substring(0, dot);
            String frac = s.substring(dot + 1);
            if (frac.length() < 1 || frac.length() > 2 || !isDigits(frac)) return false;
        }
        return isDigits(whole) && whole.length() <= 12;
    }

    static String check(String kind, String s) {
        String[] k = kind.split(" ");
        String t = k[0];
        if (t.equals("text") && (s.length() < Integer.parseInt(k[1]) || s.length() > Integer.parseInt(k[2]))) return "Length must be " + k[1] + "-" + k[2] + " characters";
        if (t.equals("digits") && (s.length() != Integer.parseInt(k[1]) || !isDigits(s))) return "Must be exactly " + k[1] + " digits";
        if (t.equals("email") && (s.length() > 120 || s.indexOf(' ') >= 0 || s.indexOf('@') < 1 || s.indexOf('@') != s.lastIndexOf('@') || s.lastIndexOf('.') < s.indexOf('@') + 2 || s.endsWith("."))) return "Invalid email";
        if (t.equals("phone")) {
            String p = s.startsWith("+") ? s.substring(1) : s;
            if (!isDigits(p) || p.length() < 10 || p.length() > 15) return "Phone must be 10-15 digits with optional leading +";
        }
        if (t.equals("date") && !validDate(s)) return "Use a real date as YYYY-MM-DD";
        if (t.equals("money") && !validMoney(s)) return "Use a positive number with up to 2 decimals";
        if (t.equals("smoney") && !validMoney(s.startsWith("-") ? s.substring(1) : s)) return "Use a number with up to 2 decimals";
        if (t.equals("rate") && (!validMoney(s) || new BigDecimal(s).compareTo(new BigDecimal("100")) > 0)) return "Rate must be 0 to 100";
        if (t.equals("yesno") && !s.equalsIgnoreCase("YES") && !s.equalsIgnoreCase("NO")) return "Type YES or NO";
        if (t.equals("choice") && !("," + k[1] + ",").contains("," + s.toUpperCase() + ",")) return "Choose one of " + k[1];
        if (t.equals("code")) {
            if (s.length() < 5 || s.length() > 30) return "Must be 5-30 characters";
            for (int i = 0; i < s.length(); i++) {
                char ch = s.charAt(i);
                if (!(ch >= 'A' && ch <= 'Z') && !(ch >= '0' && ch <= '9') && ch != '-') return "Only uppercase letters, digits and hyphens";
            }
        }
        return null;
    }

    static String ask(String label, String kind) {
        while (true) {
            System.out.print(label + " (" + kind + "): ");
            String s = in.nextLine().trim();
            if (s.equalsIgnoreCase("CANCEL")) throw new ValidationException("CANCEL");
            String err = check(kind, s);
            if (err == null) {
                if (kind.startsWith("choice") || kind.startsWith("yesno")) s = s.toUpperCase();
                return s;
            }
            System.out.println("  " + err);
        }
    }

    static String[] form(String title, String... spec) {
        String[] a = draft;
        if (a == null) {
            System.out.println("=== " + title + " (type CANCEL to discard) ===");
            a = new String[spec.length];
            for (int i = 0; i < spec.length; i++) {
                if (spec[i].endsWith("#auto")) a[i] = "(auto)";
                else a[i] = ask(spec[i].split("#")[0], spec[i].split("#")[1]);
            }
        }
        draft = a;
        while (true) {
            System.out.println("------ " + title + " - REVIEW ------");
            for (int i = 0; i < a.length; i++) System.out.println((i < 9 ? "0" : "") + (i + 1) + " " + spec[i].split("#")[0] + " : " + a[i]);
            System.out.print("[1] SAVE  [2] EDIT FIELD  [0] CANCEL: ");
            String c = in.nextLine().trim();
            if (c.equals("1")) return a;
            if (c.equals("0")) throw new ValidationException("CANCEL");
            if (c.equals("2")) {
                System.out.print("Field number: ");
                String n = in.nextLine().trim();
                int k = isDigits(n) && n.length() < 3 ? Integer.parseInt(n) - 1 : -1;
                if (k >= 0 && k < a.length && !spec[k].endsWith("#auto")) a[k] = ask(spec[k].split("#")[0], spec[k].split("#")[1]);
                else System.out.println("Invalid or non-editable field.");
            } else System.out.println("Unknown option.");
        }
    }

    static void found(Object o, String what) {
        if (o == null) throw new RecordNotFoundException(what + " not found");
    }

    static TaxParty findParty(String id) {
        for (int i = 0; i < nInd; i++) if (ind[i].getId().equals(id)) return ind[i];
        for (int i = 0; i < nCorp; i++) if (corp[i].getId().equals(id)) return corp[i];
        for (int i = 0; i < nOff; i++) if (off[i].getId().equals(id)) return off[i];
        return null;
    }

    static RegisteredTaxpayer findTaxpayer(String tin) {
        for (int i = 0; i < nInd; i++) if (ind[i].getTin().equals(tin)) return ind[i];
        for (int i = 0; i < nCorp; i++) if (corp[i].getTin().equals(tin)) return corp[i];
        return null;
    }

    static RevenueOfficer findOfficer(String staff) {
        for (int i = 0; i < nOff; i++) if (off[i].getStaffNumber().equals(staff)) return off[i];
        return null;
    }

    static TaxType findType(String id) {
        for (int i = 0; i < nTypes; i++) if (types[i].getId().equals(id)) return types[i];
        return null;
    }

    static TaxObligation findObligation(String id) {
        for (int i = 0; i < nObls; i++) if (obls[i].getId().equals(id)) return obls[i];
        return null;
    }

    static TaxDeclaration findDecl(String id) {
        for (int i = 0; i < nDecls; i++) if (decls[i].getId().equals(id)) return decls[i];
        return null;
    }

    static TaxDeclaration activeDecl(TaxObligation o) {
        for (int i = 0; i < nDecls; i++) if (decls[i].getObligation() == o && decls[i].isActive()) return decls[i];
        return null;
    }

    static TaxAssessment findAss(String id) {
        for (int i = 0; i < nAsss; i++) if (asss[i].getId().equals(id)) return asss[i];
        return null;
    }

    static TaxRefund findRefund(String id) {
        for (int i = 0; i < nRefs; i++) if (refs[i].getId().equals(id)) return refs[i];
        return null;
    }

    static BigDecimal paid(TaxAssessment s) {
        BigDecimal t = BigDecimal.ZERO;
        for (int i = 0; i < nPays; i++) if (pays[i].getAssessment() == s) t = t.add(pays[i].getAmount());
        return t;
    }

    static BigDecimal penaltiesOf(TaxObligation o) {
        BigDecimal t = BigDecimal.ZERO;
        for (int i = 0; i < nPens; i++) if (pens[i].getObligation() == o) t = t.add(pens[i].getPenaltyAmount());
        return t;
    }

    static BigDecimal balance(TaxAssessment s) {
        return s.getTotal().add(penaltiesOf(s.getDeclaration().getObligation())).subtract(paid(s));
    }

    static BigDecimal overpayment(TaxAssessment s) {
        BigDecimal approved = BigDecimal.ZERO;
        for (int i = 0; i < nRefs; i++) {
            if (refs[i].getAssessment() == s && refs[i].getStatus().equals("APPROVED")) approved = approved.add(refs[i].getRequestedAmount());
        }
        BigDecimal o = balance(s).negate().subtract(approved);
        return o.signum() < 0 ? BigDecimal.ZERO : o;
    }

    static void regIndividual() {
        String[] a = form("REGISTER INDIVIDUAL TAXPAYER", cat(cat(PARTY, REG),
            "National ID [String]#digits 16", "Occupation [String]#text 2 60", "Business name [String]#text 2 60",
            "Business start date [LocalDate]#date", "Annual turnover [BigDecimal]#money", "Resident [boolean]#yesno"));
        if (nInd >= ind.length) throw new ValidationException("Individual taxpayer storage is full");
        if (findParty(a[0]) != null) throw new DuplicateRecordException("Party ID already exists");
        if (findTaxpayer(a[6]) != null) throw new DuplicateRecordException("TIN already exists");
        for (int i = 0; i < nInd; i++) if (ind[i].getNationalId().equals(a[12])) throw new DuplicateRecordException("National ID already exists");
        IndividualTaxpayer t = new IndividualTaxpayer(a[0], a[1], a[2], a[3], a[4], LocalDate.parse(a[5]), a[6], LocalDate.parse(a[7]), a[8], a[9], a[10], a[11], a[12], a[13], a[14], LocalDate.parse(a[15]), new BigDecimal(a[16]), a[17].equals("YES"));
        t.validate();
        ind[nInd++] = t;
        System.out.println("Saved: " + t.getSummary());
    }

    static void regCorporate() {
        String[] a = form("REGISTER CORPORATE TAXPAYER", cat(cat(PARTY, REG),
            "Company reg no [String]#code", "Legal name [String]#text 3 120", "Incorporation date [LocalDate]#date",
            "Business sector [String]#text 2 60", "Authorized representative [String]#text 2 60", "Annual turnover [BigDecimal]#money"));
        if (nCorp >= corp.length) throw new ValidationException("Corporate taxpayer storage is full");
        if (findParty(a[0]) != null) throw new DuplicateRecordException("Party ID already exists");
        if (findTaxpayer(a[6]) != null) throw new DuplicateRecordException("TIN already exists");
        for (int i = 0; i < nCorp; i++) if (corp[i].getCompanyRegistrationNo().equals(a[12])) throw new DuplicateRecordException("Company registration number already exists");
        CorporateTaxpayer t = new CorporateTaxpayer(a[0], a[1], a[2], a[3], a[4], LocalDate.parse(a[5]), a[6], LocalDate.parse(a[7]), a[8], a[9], a[10], a[11], a[12], a[13], LocalDate.parse(a[14]), a[15], a[16], new BigDecimal(a[17]));
        t.validate();
        corp[nCorp++] = t;
        System.out.println("Saved: " + t.getSummary());
    }

    static void regOfficer() {
        String[] a = form("REGISTER REVENUE OFFICER", cat(PARTY,
            "Staff number [String]#text 3 20", "Department [String]#text 2 60", "Role [String]#text 2 60",
            "Hire date [LocalDate]#date", "Approval limit [BigDecimal]#money", "Active [boolean]#yesno"));
        if (nOff >= off.length) throw new ValidationException("Officer storage is full");
        if (findParty(a[0]) != null) throw new DuplicateRecordException("Party ID already exists");
        if (findOfficer(a[6]) != null) throw new DuplicateRecordException("Staff number already exists");
        RevenueOfficer o = new RevenueOfficer(a[0], a[1], a[2], a[3], a[4], LocalDate.parse(a[5]), a[6], a[7], a[8], LocalDate.parse(a[9]), new BigDecimal(a[10]), a[11].equals("YES"));
        o.validate();
        off[nOff++] = o;
        System.out.println("Saved: " + o.getSummary());
    }

    static void regType() {
        String[] a = form("REGISTER TAX TYPE", "Tax type ID [String]#text 3 20", "Tax code [String]#text 2 20", "Tax name [String]#text 3 60",
            "Rate [BigDecimal]#rate", "Filing frequency [String]#choice MONTHLY,QUARTERLY,ANNUAL", "Active [boolean]#yesno");
        if (nTypes >= types.length) throw new ValidationException("Tax type storage is full");
        if (findType(a[0]) != null) throw new DuplicateRecordException("Tax type ID already exists");
        for (int i = 0; i < nTypes; i++) if (types[i].getTaxCode().equals(a[1])) throw new DuplicateRecordException("Tax code already exists");
        TaxType t = new TaxType(a[0], a[1], a[2], new BigDecimal(a[3]), a[4], a[5].equals("YES"));
        t.validate();
        types[nTypes++] = t;
        System.out.println("Saved: " + t.getSummary());
    }

    static void createObligation() {
        String[] a = form("CREATE TAX OBLIGATION", "Obligation ID [String]#text 3 30", "Taxpayer TIN [RegisteredTaxpayer]#digits 9",
            "Tax type ID [TaxType]#text 3 20", "Period start [LocalDate]#date", "Period end [LocalDate]#date", "Due date [LocalDate]#date");
        if (nObls >= obls.length) throw new ValidationException("Obligation storage is full");
        if (findObligation(a[0]) != null) throw new DuplicateRecordException("Obligation ID already exists");
        RegisteredTaxpayer t = findTaxpayer(a[1]);
        found(t, "Taxpayer");
        TaxType ty = findType(a[2]);
        found(ty, "Tax type");
        LocalDate s = LocalDate.parse(a[3]), e = LocalDate.parse(a[4]);
        TaxObligation o = new TaxObligation(a[0], t, ty, s, e, LocalDate.parse(a[5]));
        o.validate();
        for (int i = 0; i < nObls; i++) {
            if (obls[i].getTaxpayer() == t && obls[i].getTaxType() == ty && !s.isAfter(obls[i].getPeriodEnd()) && !e.isBefore(obls[i].getPeriodStart())) {
                throw new InvalidTaxPeriodException("Period overlaps obligation " + obls[i].getId());
            }
        }
        obls[nObls++] = o;
        System.out.println("Saved: " + o.getSummary());
    }

    static void fileDeclaration() {
        String[] a = form("FILE TAX DECLARATION", "Declaration ID [String]#text 3 30", "Obligation ID [TaxObligation]#text 3 30",
            "Filing date [LocalDate]#date", "Taxable amount [BigDecimal]#money", "Declared tax [BigDecimal]#money", "Status [String]#auto");
        if (nDecls >= decls.length) throw new ValidationException("Declaration storage is full");
        if (findDecl(a[0]) != null) throw new DuplicateRecordException("Declaration ID already exists");
        TaxObligation o = findObligation(a[1]);
        found(o, "Obligation");
        if (activeDecl(o) != null) throw new DuplicateRecordException("This obligation already has an active declaration");
        LocalDate f = LocalDate.parse(a[2]);
        a[5] = f.isAfter(o.getDueDate()) ? "LATE" : "FILED";
        TaxDeclaration d = new TaxDeclaration(a[0], o, f, new BigDecimal(a[3]), new BigDecimal(a[4]), a[5]);
        d.validate();
        decls[nDecls++] = d;
        System.out.println("Saved: " + d.getSummary());
    }

    static void assessDeclaration() {
        String[] a = form("ASSESS DECLARATION", "Assessment ID [String]#text 3 30", "Declaration ID [TaxDeclaration]#text 3 30",
            "Assessed tax [BigDecimal]#money", "Adjustment amount [BigDecimal]#smoney", "Assessment date [LocalDate]#date", "Status [String]#auto");
        if (nAsss >= asss.length) throw new ValidationException("Assessment storage is full");
        if (findAss(a[0]) != null) throw new DuplicateRecordException("Assessment ID already exists");
        TaxDeclaration d = findDecl(a[1]);
        found(d, "Declaration");
        if (d.getStatus().equals("REJECTED")) throw new InvalidStatusTransitionException("A rejected declaration cannot be assessed");
        for (int i = 0; i < nAsss; i++) {
            if (asss[i].getDeclaration() == d && !asss[i].getStatus().equals("CANCELLED")) throw new DuplicateRecordException("Declaration already has an assessment");
        }
        TaxAssessment s = new TaxAssessment(a[0], d, new BigDecimal(a[2]), new BigDecimal(a[3]), LocalDate.parse(a[4]), "DRAFT");
        s.validate();
        asss[nAsss++] = s;
        System.out.println("Saved: " + s.getSummary());
    }

    static void confirmAssessment() {
        System.out.print("Assessment ID: ");
        TaxAssessment s = findAss(in.nextLine().trim());
        found(s, "Assessment");
        System.out.print("1 Confirm  2 Cancel  0 Back: ");
        String c = in.nextLine().trim();
        if (c.equals("1") || c.equals("2")) {
            if (!s.getStatus().equals("DRAFT")) throw new InvalidStatusTransitionException("Only a DRAFT assessment can change status");
        }
        if (c.equals("1")) {
            s.validate();
            s.setStatus("CONFIRMED");
            s.getDeclaration().setStatus("ASSESSED");
            System.out.println("Confirmed: " + s.getSummary());
        } else if (c.equals("2")) {
            s.setStatus("CANCELLED");
            System.out.println("Cancelled: " + s.getSummary());
        }
    }

    static void recordPayment() {
        String[] a = form("RECORD TAX PAYMENT", "Payment ID [String]#text 3 30", "Assessment ID [TaxAssessment]#text 3 30",
            "Payment reference [String]#text 3 40", "Amount [BigDecimal]#money", "Payment date [LocalDate]#date", "Payment method [String]#choice CASH,BANK,MOBILE");
        if (nPays >= pays.length) throw new ValidationException("Payment storage is full");
        TaxAssessment s = findAss(a[1]);
        found(s, "Assessment");
        for (int i = 0; i < nPays; i++) {
            if (pays[i].getPaymentReference().equals(a[2])) throw new DuplicateRecordException("Payment reference already used");
            if (pays[i].getId().equals(a[0])) throw new DuplicateRecordException("Payment ID already exists");
        }
        TaxPayment p = new TaxPayment(a[0], s, a[2], new BigDecimal(a[3]), LocalDate.parse(a[4]), a[5]);
        p.validate();
        if (p.getAmount().compareTo(balance(s)) > 0) throw new OverpaymentException("Amount exceeds outstanding balance of " + balance(s));
        pays[nPays++] = p;
        System.out.println("Saved: " + p.getSummary());
        System.out.println("Remaining balance: " + balance(s));
    }

    static void recordPenalty() {
        String[] a = form("CALCULATE / RECORD PENALTY", "Penalty ID [String]#text 3 30", "Obligation ID [TaxObligation]#text 3 30",
            "Penalty type [String]#choice LATE_FILING", "Base amount [BigDecimal]#money", "Penalty rate [BigDecimal]#rate", "Penalty amount [BigDecimal]#auto");
        if (nPens >= pens.length) throw new ValidationException("Penalty storage is full");
        TaxObligation o = findObligation(a[1]);
        found(o, "Obligation");
        TaxDeclaration d = activeDecl(o);
        if (d == null || !d.getFilingDate().isAfter(o.getDueDate())) throw new PrerequisiteMissingException("No late declaration exists for this obligation");
        for (int i = 0; i < nPens; i++) {
            if (pens[i].getId().equals(a[0])) throw new DuplicateRecordException("Penalty ID already exists");
            if (pens[i].getObligation() == o && pens[i].getPenaltyType().equals(a[2])) throw new DuplicateRecordException("Penalty already exists for this obligation and type");
        }
        BigDecimal base = new BigDecimal(a[3]), rate = new BigDecimal(a[4]);
        BigDecimal amount = base.multiply(rate).divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        Penalty p = new Penalty(a[0], o, a[2], base, rate, amount);
        p.validate();
        pens[nPens++] = p;
        System.out.println("Saved: " + p.getSummary());
    }

    static void refund() {
        System.out.print("1 Request refund  2 Approve refund  0 Back: ");
        String c = in.nextLine().trim();
        if (c.equals("1")) {
            String[] a = form("REQUEST REFUND", "Refund ID [String]#text 3 30", "Taxpayer TIN [RegisteredTaxpayer]#digits 9",
                "Assessment ID [TaxAssessment]#text 3 30", "Requested amount [BigDecimal]#money", "Request date [LocalDate]#date", "Status [String]#auto");
            if (nRefs >= refs.length) throw new ValidationException("Refund storage is full");
            if (findRefund(a[0]) != null) throw new DuplicateRecordException("Refund ID already exists");
            RegisteredTaxpayer t = findTaxpayer(a[1]);
            found(t, "Taxpayer");
            TaxAssessment s = findAss(a[2]);
            found(s, "Assessment");
            if (s.getDeclaration().getObligation().getTaxpayer() != t) throw new ValidationException("This assessment does not belong to the taxpayer");
            for (int i = 0; i < nRefs; i++) {
                if (refs[i].getAssessment() == s && refs[i].getStatus().equals("PENDING")) throw new DuplicateRecordException("A pending refund already exists for this assessment");
            }
            BigDecimal over = overpayment(s);
            if (over.signum() <= 0) throw new PrerequisiteMissingException("There is no verified overpayment for this assessment");
            BigDecimal req = new BigDecimal(a[3]);
            if (req.compareTo(over) > 0) throw new OverpaymentException("Requested amount exceeds the overpayment of " + over);
            TaxRefund r = new TaxRefund(a[0], t, s, req, LocalDate.parse(a[4]), "PENDING");
            r.validate();
            refs[nRefs++] = r;
            System.out.println("Saved: " + r.getSummary());
        } else if (c.equals("2")) {
            System.out.print("Refund ID: ");
            TaxRefund r = findRefund(in.nextLine().trim());
            found(r, "Refund");
            System.out.print("Officer staff number: ");
            RevenueOfficer o = findOfficer(in.nextLine().trim());
            found(o, "Officer");
            if (!o.isActive()) throw new UnauthorizedApprovalException("Officer is not active");
            if (o.getApprovalLimit().compareTo(r.getRequestedAmount()) < 0) throw new UnauthorizedApprovalException("Refund is above the officer approval limit of " + o.getApprovalLimit());
            if (!r.getStatus().equals("PENDING")) throw new InvalidStatusTransitionException("Only a PENDING refund can be approved");
            if (overpayment(r.getAssessment()).compareTo(r.getRequestedAmount()) < 0) throw new OverpaymentException("Overpayment no longer covers this refund");
            r.setStatus("APPROVED");
            System.out.println("Approved: " + r.getSummary());
        }
    }

    static String blocked(RegisteredTaxpayer t) {
        if (!t.isActive()) return "taxpayer is not active";
        for (int i = 0; i < nObls; i++) {
            TaxObligation o = obls[i];
            if (o.getTaxpayer() != t) continue;
            TaxDeclaration d = activeDecl(o);
            if (d == null) {
                if (o.getDueDate().isBefore(LocalDate.now())) return "overdue obligation " + o.getId() + " has no declaration";
                continue;
            }
            if (!d.getStatus().equals("ASSESSED")) return "declaration " + d.getId() + " is unresolved";
            for (int j = 0; j < nAsss; j++) {
                if (asss[j].getDeclaration() == d && asss[j].getStatus().equals("CONFIRMED") && balance(asss[j]).signum() > 0) {
                    return "unpaid balance " + balance(asss[j]) + " on assessment " + asss[j].getId();
                }
            }
        }
        return null;
    }

    static void clearance() {
        String[] a = form("REQUEST / ISSUE TAX CLEARANCE", "Clearance ID [String]#text 3 30", "Taxpayer TIN [RegisteredTaxpayer]#digits 9",
            "Request date [LocalDate]#date", "Expiry date [LocalDate]#date", "Status [String]#auto", "Approved by staff number [RevenueOfficer]#text 3 20");
        if (nClrs >= clrs.length) throw new ValidationException("Clearance storage is full");
        for (int i = 0; i < nClrs; i++) if (clrs[i].getId().equals(a[0])) throw new DuplicateRecordException("Clearance ID already exists");
        RegisteredTaxpayer t = findTaxpayer(a[1]);
        found(t, "Taxpayer");
        RevenueOfficer o = findOfficer(a[5]);
        found(o, "Officer");
        if (!o.isActive()) throw new UnauthorizedApprovalException("Officer is not active");
        String reason = blocked(t);
        if (reason != null) throw new PrerequisiteMissingException("Clearance denied: " + reason);
        TaxClearance c = new TaxClearance(a[0], t, LocalDate.parse(a[2]), LocalDate.parse(a[3]), "APPROVED", o);
        c.validate();
        clrs[nClrs++] = c;
        System.out.println("Saved: " + c.getSummary());
    }

    static Identifiable[] all() {
        Identifiable[] r = new Identifiable[1500];
        int n = 0;
        for (int i = 0; i < nInd; i++) r[n++] = ind[i];
        for (int i = 0; i < nCorp; i++) r[n++] = corp[i];
        for (int i = 0; i < nOff; i++) r[n++] = off[i];
        for (int i = 0; i < nTypes; i++) r[n++] = types[i];
        for (int i = 0; i < nObls; i++) r[n++] = obls[i];
        for (int i = 0; i < nDecls; i++) r[n++] = decls[i];
        for (int i = 0; i < nAsss; i++) r[n++] = asss[i];
        for (int i = 0; i < nPays; i++) r[n++] = pays[i];
        for (int i = 0; i < nPens; i++) r[n++] = pens[i];
        for (int i = 0; i < nRefs; i++) r[n++] = refs[i];
        for (int i = 0; i < nClrs; i++) r[n++] = clrs[i];
        nAll = n;
        return r;
    }

    static void viewAll() {
        Identifiable[] r = all();
        if (nAll == 0) System.out.println("No records yet.");
        for (int i = 0; i < nAll; i++) System.out.println(((Validatable) r[i]).getSummary());
    }

    static void search() {
        System.out.print("Enter ID or TIN: ");
        String q = in.nextLine().trim();
        Identifiable[] r = all();
        boolean hit = false;
        for (int i = 0; i < nAll; i++) {
            boolean match = r[i].getId().equals(q);
            if (r[i] instanceof RegisteredTaxpayer && ((RegisteredTaxpayer) r[i]).getTin().equals(q)) match = true;
            if (match) {
                System.out.println("--------------------");
                ((Validatable) r[i]).printDetails();
                hit = true;
            }
        }
        if (!hit) throw new RecordNotFoundException("No record found for " + q);
    }

    static RegisteredTaxpayer askTaxpayer() {
        System.out.print("Taxpayer TIN: ");
        RegisteredTaxpayer t = findTaxpayer(in.nextLine().trim());
        found(t, "Taxpayer");
        return t;
    }

    static void declHistory() {
        RegisteredTaxpayer t = askTaxpayer();
        int n = 0;
        for (int i = 0; i < nDecls; i++) {
            if (decls[i].getObligation().getTaxpayer() == t) {
                System.out.println(decls[i].getSummary());
                n++;
            }
        }
        if (n == 0) System.out.println("No declarations for this taxpayer.");
    }

    static void assHistory() {
        RegisteredTaxpayer t = askTaxpayer();
        int n = 0;
        for (int i = 0; i < nAsss; i++) {
            if (asss[i].getDeclaration().getObligation().getTaxpayer() == t) {
                System.out.println(asss[i].getSummary());
                n++;
            }
        }
        if (n == 0) System.out.println("No assessments for this taxpayer.");
    }

    static void update() {
        System.out.println("1 Taxpayer status   2 Taxpayer district   3 Officer active");
        System.out.println("4 Tax type active   5 Reject declaration   6 Adjust assessment");
        System.out.print("Choose: ");
        String c = in.nextLine().trim();
        if (c.equals("1")) {
            RegisteredTaxpayer t = askTaxpayer();
            if (t.getTaxpayerStatus().equals("CLOSED")) throw new InvalidStatusTransitionException("A CLOSED taxpayer cannot change status");
            t.setTaxpayerStatus(ask("New status", "choice ACTIVE,SUSPENDED,CLOSED"));
            System.out.println("Updated: " + t.getSummary());
        } else if (c.equals("2")) {
            RegisteredTaxpayer t = askTaxpayer();
            t.setDistrict(ask("New district", "text 2 60"));
            System.out.println("Updated: " + t.getSummary());
        } else if (c.equals("3")) {
            System.out.print("Officer staff number: ");
            RevenueOfficer o = findOfficer(in.nextLine().trim());
            found(o, "Officer");
            o.setActive(ask("Active", "yesno").equals("YES"));
            System.out.println("Updated: " + o.getSummary());
        } else if (c.equals("4")) {
            System.out.print("Tax type ID: ");
            TaxType t = findType(in.nextLine().trim());
            found(t, "Tax type");
            t.setActive(ask("Active", "yesno").equals("YES"));
            System.out.println("Updated: " + t.getSummary());
        } else if (c.equals("5")) {
            System.out.print("Declaration ID: ");
            TaxDeclaration d = findDecl(in.nextLine().trim());
            found(d, "Declaration");
            if (d.getStatus().equals("ASSESSED") || d.getStatus().equals("REJECTED")) throw new InvalidStatusTransitionException("This declaration cannot be rejected from status " + d.getStatus());
            d.setStatus("REJECTED");
            System.out.println("Updated: " + d.getSummary());
        } else if (c.equals("6")) {
            System.out.print("Assessment ID: ");
            TaxAssessment s = findAss(in.nextLine().trim());
            found(s, "Assessment");
            if (!s.getStatus().equals("CONFIRMED")) throw new InvalidStatusTransitionException("Only a CONFIRMED assessment can be adjusted");
            BigDecimal adj = new BigDecimal(ask("New adjustment amount", "smoney"));
            if (s.getAssessedTax().add(adj).signum() < 0) throw new ValidationException("Assessment total cannot be negative");
            s.setAdjustmentAmount(adj);
            System.out.println("Updated: " + s.getSummary());
        } else {
            System.out.println("Unknown option.");
        }
    }

    static void statement() {
        RegisteredTaxpayer t = askTaxpayer();
        System.out.println("======== TAXPAYER STATEMENT ========");
        t.printDetails();
        System.out.println("--- Obligations ---");
        for (int i = 0; i < nObls; i++) if (obls[i].getTaxpayer() == t) System.out.println(obls[i].getSummary());
        System.out.println("--- Assessments ---");
        BigDecimal due = BigDecimal.ZERO;
        for (int i = 0; i < nAsss; i++) {
            TaxAssessment s = asss[i];
            if (s.getDeclaration().getObligation().getTaxpayer() == t) {
                System.out.println(s.getSummary() + " | paid " + paid(s) + " | balance " + balance(s));
                if (s.getStatus().equals("CONFIRMED")) due = due.add(balance(s));
            }
        }
        System.out.println("Total outstanding: " + due);
    }

    static void outstanding() {
        int n = 0;
        for (int i = 0; i < nAsss; i++) {
            if (asss[i].getStatus().equals("CONFIRMED") && balance(asss[i]).signum() > 0) {
                System.out.println(asss[i].getSummary() + " | balance " + balance(asss[i]));
                n++;
            }
        }
        if (n == 0) System.out.println("No outstanding balances.");
    }

    static void reports() {
        BigDecimal assessed = BigDecimal.ZERO, owed = BigDecimal.ZERO, paidAll = BigDecimal.ZERO, pen = BigDecimal.ZERO;
        for (int i = 0; i < nAsss; i++) {
            if (asss[i].getStatus().equals("CONFIRMED")) {
                assessed = assessed.add(asss[i].getTotal());
                if (balance(asss[i]).signum() > 0) owed = owed.add(balance(asss[i]));
            }
        }
        for (int i = 0; i < nPays; i++) paidAll = paidAll.add(pays[i].getAmount());
        for (int i = 0; i < nPens; i++) pen = pen.add(pens[i].getPenaltyAmount());
        System.out.println("======== TAX REPORT ========");
        System.out.println("Individuals: " + nInd + " | Corporates: " + nCorp + " | Officers: " + nOff + " | Tax types: " + nTypes);
        System.out.println("Obligations: " + nObls + " | Declarations: " + nDecls + " | Assessments: " + nAsss);
        System.out.println("Payments: " + nPays + " | Penalties: " + nPens + " | Refunds: " + nRefs + " | Clearances: " + nClrs);
        System.out.println("Total assessed (confirmed): " + assessed);
        System.out.println("Total penalties           : " + pen);
        System.out.println("Total paid                : " + paidAll);
        System.out.println("Total outstanding         : " + owed);
    }

    static void polymorphism() {
        TaxParty[] parties = new TaxParty[250];
        int n = 0;
        for (int i = 0; i < nInd; i++) parties[n++] = ind[i];
        for (int i = 0; i < nCorp; i++) parties[n++] = corp[i];
        for (int i = 0; i < nOff; i++) parties[n++] = off[i];
        System.out.println("--- TaxParty[] ---");
        for (int i = 0; i < n; i++) {
            System.out.println(parties[i].getPartyType() + " -> " + parties[i].getDisplayName());
            System.out.println("   " + parties[i].getSummary());
        }
        System.out.println("--- Identifiable[] ---");
        Identifiable[] r = all();
        for (int i = 0; i < nAll; i++) System.out.println(r[i].getId() + " | " + r[i].getDisplayName() + " | active=" + r[i].isActive());
    }
}