import javax.swing.*;
import java.nio.file.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;


// Provider functions - Madison Walton
class ProviderTerminal 
{
    ChocAnController chocAn;
    ServiceController services;
    ServiceRecordRepository records;
    Provider provider; // whoever logged in

    ProviderTerminal(Data data, ChocAnController chocAn) 
    {
        this.chocAn = chocAn;
        this.records = data.records;
        this.services = new ServiceController(chocAn.directory, data.records);
    }


    boolean authProvider() {
        String id = JOptionPane.showInputDialog("Enter provider number:");
        if (id == null) return false;
        provider = chocAn.verifyProvider(id.trim());
        if (provider == null) 
        {
            Dialogs.show("Provider does not exist.");
            return false;
        }
        Dialogs.show("Welcome, " + provider.name() + ".");
        return true;
    }

    // called by MainMenu.java
    void setVisible(boolean visible) {
        String[] options = {"Validate Member", "Request Provider Directory", "Request Service History", "Bill ChocAn", "Receive Service Report"};

        while (true) 
        {
            int choice = Dialogs.menu("Provider Menu - " + provider.name(), options);
            if (choice == 0) validateMember();
            else if (choice == 1) requestProviderDirectory();
            else if (choice == 2) requestServiceHistory();
            else if (choice == 3) billChocAn();
            else if (choice == 4) receiveServiceReport();
            else return; // closing the menu logs out
        }
    }



    // the member card swipe: Validated / Invalid number / Member suspended
    void validateMember() {
        String number = Dialogs.ask("Member number", 9, 9, true);
        if (number == null) return;
        Dialogs.show(chocAn.verifyMember(number));
    }


    //Request Provider Directory - Madison Walton
    void requestProviderDirectory() 
    {
        Dialogs.show(chocAn.directory.toString());

        String email = JOptionPane.showInputDialog("Enter email address:");
        if (email == null) return;
        Dialogs.show("Provider directory prepared for " + email + ".\nEmail delivery is simulated.");
    }


    //Request Service History - Madison Walton
    void requestServiceHistory() 
    {
        String number = Dialogs.ask("Member number", 9, 9, true);
        if (number == null) return;
        Member member = chocAn.data.members.findMember(number);
        if (member == null) 
        {
            Dialogs.show("Member does not exist.");
            return;
        }

        String text = "--- Service History ---\n";
        text += "Member: " + member.name() + "\n";
        text += "Member Number: " + member.number() + "\n";

        boolean found = false;

        for (ServiceRecord r : records.records) 
        {
            if (r.member().number().equals(number)) 
            {
                text += "\nDate: " + Data.DATE.format(r.serviceDate()) + "\n";
                text += "Provider: " + r.provider().name() + "\n";
                text += "Service: " + r.service().name() + "\n";
                text += "Service Code: " + r.service().code() + "\n";
                text += String.format("Fee: $%.2f%n", r.service().feeCents() / 100.0);
                text += "Comments: " + r.comments() + "\n";

                found = true;
            }
        }

        if (!found) 
        {
            text += "No service history found.\n";
        }
        Dialogs.show(text);
    }


    //Bill ChocAn - Madison Walton
    void billChocAn() 
    {
        String memberNumber = Dialogs.ask("Member number", 9, 9, true);
        if (memberNumber == null) return;

        String status = chocAn.verifyMember(memberNumber);
        if (status.equals("Invalid number")) 
        {
            Dialogs.show("Member does not exist. Billing cancelled.");
            return;
        }
        if (status.equals("Member suspended")) 
        {
            Dialogs.show("Member suspended. Billing cancelled.");
            return;
        }
        Member member = chocAn.data.members.findMember(memberNumber);
        Dialogs.show("Validated: " + member.name());

        String date = JOptionPane.showInputDialog("Enter date of service (MM-DD-YYYY):");
        if (date == null) return;

        LocalDate serviceDate;
        try 
        {
            serviceDate = LocalDate.parse(date.trim(), Data.DATE);
        } 
        catch (DateTimeParseException e) 
        {
            Dialogs.show("Invalid date. Billing cancelled.");
            return;
        }

        String code = JOptionPane.showInputDialog("Enter service code:");
        if (code == null) return;

        Service selectedService = services.validateServiceCode(code.trim());

        if (selectedService == null) 
        {
            Dialogs.show("Invalid service code. Billing cancelled.");
            return;
        }

        if (!Dialogs.confirm("Selected service: " + selectedService.name() + "\n"
                + String.format("Fee: $%.2f%n", selectedService.feeCents() / 100.0)
                + "Is this the correct service?")) 
        {
            Dialogs.show("Billing cancelled.");
            return;
        }

        String comments = askComments();
        if (comments == null) return;

        services.recordService(member, provider, selectedService, serviceDate, comments);

        Dialogs.show("Bill submitted successfully.\n"
                + "Member: " + member.name() + "\n"
                + "Service: " + selectedService.name() + "\n"
                + "Service Code: " + selectedService.code() + "\n"
                + String.format("Fee: $%.2f", selectedService.feeCents() / 100.0));
    }


    //Recieve Service Report - Madison Walton
    // saved to reports/ServiceReport_<number>.txt
    void receiveServiceReport() 
    {
        Path file = Path.of("reports", "ServiceReport_" + provider.number() + ".txt");

        String text = "ChocAn Service Report\n";
        text += "Provider: " + provider.name() + "\n";
        text += "Provider Number: " + provider.number() + "\n\n";

        boolean found = false;
        double totalFees = 0.0;

        for (ServiceRecord r : records.records) 
        {
            if (r.provider().number().equals(provider.number())) 
            {
                text += "Member Number: " + r.member().number() + "\n";
                text += "Date: " + Data.DATE.format(r.serviceDate()) + "\n";
                text += "Service: " + r.service().name() + "\n";
                text += "Service Code: " + r.service().code() + "\n";
                text += String.format("Fee: $%.2f%n", r.service().feeCents() / 100.0);
                text += "Comments: " + r.comments() + "\n\n";

                totalFees += r.service().feeCents() / 100.0;
                found = true;
            }
        }

        if (!found) 
        {
            text += "No services have been billed.\n";
        }

        text += String.format("Total Fees: $%.2f%n", totalFees);
        Data.write(file, text);

        Dialogs.show(text + "\nService report saved to " + file + ".");
        String email = JOptionPane.showInputDialog("Enter email address:");
        if (email == null) return;
        Dialogs.show("Report prepared for " + email + ".\nEmail delivery is simulated.");
    }



    // optional, up to 100 characters (commas are fine, comments are the last csv column)
    String askComments() {
        while (true) 
        {
            String comments = JOptionPane.showInputDialog("Enter comments (optional, up to 100 characters):");
            if (comments == null) return null;
            if (comments.length() <= 100) return comments.trim();
            Dialogs.show("Comments must be 100 characters or less. Please retry.");
        }
    }
}




// records billed services into data/records.csv - Madison Walton
class ServiceController 
{
    ProviderDirectory directory;
    ServiceRecordRepository records;

    ServiceController(ProviderDirectory directory, ServiceRecordRepository records) {
        this.directory = directory;
        this.records = records;
    }

    // null if the code isn't in the provider directory
    Service validateServiceCode(String code) {
        return directory.getService(code);
    }

    ServiceRecord recordService(Member member, Provider provider, Service service, LocalDate serviceDate, String comments) {
        ServiceRecord record = new ServiceRecord(serviceDate, LocalDateTime.now(), member, provider, service, comments);
        records.save(record);
        return record;
    }
}




// alphabetical list of services the provider can bill - Madison Walton
class ProviderDirectory 
{
    Map<String, Service> services;

    ProviderDirectory(Map<String, Service> services) {
        this.services = services;
    }

    Service getService(String code) {
        return services.get(code);
    }

    List<Service> getProviderDirectory() {
        List<Service> entries = new ArrayList<>(services.values());
        entries.sort((a, b) -> a.name().compareToIgnoreCase(b.name()));
        return entries;
    }

    public String toString() {
        String text = "--- Provider Directory ---\n";
        for (Service service : getProviderDirectory()) 
        {
            text += "\nService: " + service.name() + "\n";
            text += "Service Code: " + service.code() + "\n";
            text += String.format("Fee: $%.2f%n", service.feeCents() / 100.0);
        }
        return text;
    }
}
