import javax.swing.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;


class ManagerTerminal 
{
    ReportController reports;
    ChocAnController chocAn;


    ManagerTerminal(Data data, ChocAnController chocAn) 
    {
        this.reports= new ReportController(data);
        this.chocAn = chocAn;
    }


    boolean authManager() {
        String id = JOptionPane.showInputDialog("manager id:");
        if (!chocAn.verifyManager(id)) 
            {
            displayError("invalid manager id");
            return false;
        }
        return true;
    }

    // called by MainMenuu.java
    void setVisible(boolean visible) {
        String[] options = {"member report","provider report","summary report","run main accounting"};
        UIManager.put("OptionPane.minimumSize", new java.awt.Dimension());
        
        while (true) 
        {
            int choice = JOptionPane.showOptionDialog(null, null, "Manager", 0, -1, null, options, null);
            if (choice == 0) requestMemberServiceReport();
            else if (choice== 1) requestProviderReport();
            else if (choice== 2) requestPayableAccountsReport();
            else if (choice== 3) runWeeklyAccounting();
            else return;
        }
    }



    LocalDate askWeek() 
    {
        String date= JOptionPane.showInputDialog("last day of the week (MM-DD-YYYY):");
        return LocalDate.parse(date, Data.DATE);
    }


    void requestMemberServiceReport() {
        LocalDate week = askWeek();
        String id = JOptionPane.showInputDialog("member number:");
        MemberReport report =reports.createMemberReport(id, week);
        if (report==null) displayError("member not found");
        else displayReport(report);
    }


    void requestProviderReport() {
        LocalDate week = askWeek();
        String id=JOptionPane.showInputDialog("provider number:");
        ProviderReport report=reports.createProviderReport(id,week);
        
        if (report==null) 
            { displayError("provider not found");}
        else 
            { displayReport(report);}
    }


    void requestPayableAccountsReport() 
    {
        displayReport(reports.createSummaryReport(askWeek()));
    }

    void runWeeklyAccounting() 
    {
        reports.runWeeklyAccounting(askWeek());
    }

    void displayReport(Report report) 
    {
        JOptionPane.showMessageDialog(null, report.toString());
    }

    void displayError(String message) 
    {
        JOptionPane.showMessageDialog(null, message);
    }


}





class ReportController 
{
    AccountingController accounting;
    MemberRepository members;
    ProviderRepository providers;



    ReportController(Data data) {
        accounting = new AccountingController(data.records);
        members = data.members;
        providers = data.providers;
    }





    MemberReport createMemberReport(String memberId, LocalDate week) {
        Member member= members.findMember(memberId);
        if (member==null) return null;
        return accounting.generateMemberReport(member, week);
    }

    ProviderReport createProviderReport(String providerId, LocalDate week) {
        Provider provider=providers.findProvider(providerId);
        if (provider==null) return null;
        return accounting.generateProviderReport(provider, week);
    }

    PayableAccountsReport createSummaryReport(LocalDate week) {
        return accounting.generatePayableAccountsReport(week);
    }



    void runWeeklyAccounting(LocalDate week) {
        accounting.runWeeklyAccounting(week);
    }

}





// makes the reports from service records
class AccountingController {
    ServiceRecordRepository records;

    AccountingController(ServiceRecordRepository records) {
        this.records=records;
    }


    MemberReport generateMemberReport(Member member, LocalDate week) {
        MemberReport report     = new MemberReport();
        report.reportDate       = week;
        report.member           = member;


        for (ServiceRecord r : records.findByWeek(week)) 
        {
            if (r.member().number().equals(member.number())) report.servicesReceived.add(r);
        }
        
        // sort by service date
        report.servicesReceived.sort( (a, b) -> a.serviceDate().compareTo(b.serviceDate()) );
        return report;
    }

    ProviderReport generateProviderReport(Provider provider, LocalDate week) {
        ProviderReport report       = new ProviderReport();
        report.reportDate           = week;
        report.provider             = provider;

        for (ServiceRecord r : records.findByWeek(week)) 
        {
            if (r.provider().number().equals(provider.number())) 
            {
                report.serviceRecords.add(r);
                report.consultationCount++;
                report.totalWeeklyFee+= r.service().feeCents()/ 100.0;
            }
        }

        return report;
    }



    // one row for each provider who did something this week
    PayableAccountsReport generatePayableAccountsReport(LocalDate week) 
    {
        PayableAccountsReport summary=new PayableAccountsReport();
        summary.reportDate=week;
        for (Provider provider : providersThisWeek(week)) {
            PaymentRow row=new PaymentRow();

            row.report          =generateProviderReport(provider, week);
            row.provider        = provider;
            row.numConsultations= row.report.consultationCount;
            row.feeTotal        = row.report.totalWeeklyFee;

            summary.report.add(row);
            summary.totalProviders++;
            summary.totalConsultations += row.numConsultations;
            summary.overallFeeTotal += row.feeTotal;
        }
        return summary;
    }

    // one line for each provider: who to pay and how much
    List<EFTRecord> generateEFTRecords(LocalDate week) {
        List<EFTRecord> eft = new ArrayList<>();
        for (PaymentRow row : generatePayableAccountsReport(week).report) {
            EFTRecord record = new EFTRecord();

            record.provider         = row.provider;
            record.transferAmount   = row.feeTotal;
            eft.add(record);
        }
        return eft;
    }

    // main accounting: saves every report for the week into reports/week-YYYY-MM-DD/
    // member and provider reports are named <name>_<date>.txt like the spec says
    void runWeeklyAccounting(LocalDate week) {
        Path folder = Path.of("reports", "week-" + week);
        String date = Data.DATE.format(week);

        for (ServiceRecord r : records.findByWeek(week)) {
            Member member = r.member();
            Data.write(folder.resolve(member.name() + "_" + date + ".txt"), generateMemberReport(member, week).toString());
        }
        for (Provider provider : providersThisWeek(week)) {
            Data.write(folder.resolve(provider.name() + "_" + date + ".txt"), generateProviderReport(provider, week).toString());
        }
        Data.write(folder.resolve("summary.txt"), generatePayableAccountsReport(week).toString());

        String eft = "";
        for (EFTRecord record : generateEFTRecords(week)) {
            eft += record + "\n";
        }
        Data.write(folder.resolve("eft.csv"), eft);
    }

    List<Provider> providersThisWeek(LocalDate week) {
        List<Provider> providers = new ArrayList<>();
        for (ServiceRecord r : records.findByWeek(week)) {
            if (!providers.contains(r.provider())) providers.add(r.provider());
        }
        return providers;
    }
}





//////////////
// REPORTS (see diagram)
////////////
/// 
/// ///////////
/// //toString methods generated by ai (lazy..)
/// ///////////
abstract class Report {
    LocalDate reportDate;
}

class MemberReport extends Report {
    Member member;
    List<ServiceRecord> servicesReceived = new ArrayList<>();

    public String toString() {
        Address a = member.address();
        String text = "MEMBER REPORT - week ending " + Data.DATE.format(reportDate) + "\n\n";
        text += member.name() + "\n";
        text += "member #" + member.number() + "\n";
        text += a.street() + "\n";
        text += a.city() + ", " + a.state() + " " + a.zip() + "\n\n";
        for (ServiceRecord r : servicesReceived) {
            text += Data.DATE.format(r.serviceDate()) + "   " + r.provider().name() + "   " + r.service().name() + "\n";
        }
        return text;
    }
}

class ProviderReport extends Report {
    Provider provider;
    List<ServiceRecord> serviceRecords = new ArrayList<>();
    int consultationCount = 0;
    double totalWeeklyFee = 0;

    public String toString() {
        Address a = provider.address();
        String text = "PROVIDER REPORT - week ending " + Data.DATE.format(reportDate) + "\n\n";
        text += provider.name() + "\n";
        text += "provider #" + provider.number() + "\n";
        text += a.street() + "\n";
        text += a.city() + ", " + a.state() + " " + a.zip() + "\n\n";
        for (ServiceRecord r : serviceRecords) {
            text += "service date: " + Data.DATE.format(r.serviceDate()) + "\n";
            text += "received: " + Data.TIME.format(r.receivedDateTime()) + "\n";
            text += "member: " + r.member().name() + " #" + r.member().number() + "\n";
            text += "service code: " + r.service().code() + "\n";
            text += "fee: $" + String.format("%.2f", r.service().feeCents() / 100.0) + "\n\n";
        }
        text += "total consultations: " + consultationCount + "\n";
        text += "total fee: $" + String.format("%.2f", totalWeeklyFee) + "\n";
        return text;
    }
}

class PaymentRow {
    Provider provider;
    int numConsultations;
    double feeTotal;
    ProviderReport report;
}

// the summary report
class PayableAccountsReport extends Report {
    List<PaymentRow> report = new ArrayList<>();
    int totalProviders = 0;
    int totalConsultations = 0;
    double overallFeeTotal = 0;

    public String toString() {
        String text = "SUMMARY REPORT - week ending " + Data.DATE.format(reportDate) + "\n\n";
        for (PaymentRow row : report) {
            text += row.provider.name() + ": " + row.numConsultations + " consultations, $" + String.format("%.2f", row.feeTotal) + "\n";
        }
        text += "\ntotal providers: " + totalProviders + "\n";
        text += "total consultations: " + totalConsultations + "\n";
        text += "total fee: $" + String.format("%.2f", overallFeeTotal) + "\n";
        return text;
    }
}

class EFTRecord {
    Provider provider;
    double transferAmount;

    public String toString() {
        return provider.name() + "," + provider.number() + "," + String.format("%.2f", transferAmount);
    }
}
