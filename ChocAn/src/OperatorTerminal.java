import javax.swing.*;


// Operator functions - Greyson Reynolds
class OperatorTerminal 
{
    ChocAnController chocAn;

    OperatorTerminal(ChocAnController chocAn) 
    {
        this.chocAn = chocAn;
    }


    boolean authOperator() {
        String id = JOptionPane.showInputDialog("operator id:");
        if (id == null) return false;
        if (!chocAn.verifyOperator(id.trim())) 
        {
            Dialogs.show("invalid operator id");
            return false;
        }
        return true;
    }

    // called by MainMenu.java
    void setVisible(boolean visible) {
        String[] options = {"Add Member", "Edit Member", "Delete Member", "Add Provider", "Edit Provider", "Delete Provider"};

        while (true) 
        {
            int choice = Dialogs.menu("Operator Menu", options);
            if (choice == 0) addMember();
            else if (choice == 1) editMember();
            else if (choice == 2) deleteMember();
            else if (choice == 3) addProvider();
            else if (choice == 4) editProvider();
            else if (choice == 5) deleteProvider();
            else return; // closing the menu logs out
        }
    }



    void addMember() {
        String name = Dialogs.ask("Name", 1, 25, false);
        if (name == null) return;

        String number = Dialogs.ask("Member number", 9, 9, true);
        if (number == null) return;
        if (chocAn.data.members.findMember(number) != null) 
        {
            Dialogs.show("Member " + number + " already exists.");
            return;
        }

        Address address = askAddress();
        if (address == null) return;

        chocAn.members.addMember(new Member(number, name, true, address));
        Dialogs.show("Member added.");
    }

    void editMember() {
        String number = Dialogs.ask("Member number", 9, 9, true);
        if (number == null) return;
        Member member = chocAn.data.members.findMember(number);
        if (member == null) 
        {
            Dialogs.show("Member does not exist.");
            return;
        }

        Dialogs.show("Enter updated member information.");
        String name = Dialogs.ask("New name", 1, 25, false);
        if (name == null) return;
        Address address = askAddress();
        if (address == null) return;

        // membership status is changed by Acme, not the operator
        chocAn.members.modifyMember(number, new Member(number, name, member.active(), address));
        Dialogs.show("Member updated.");
    }

    void deleteMember() {
        String number = Dialogs.ask("Member number", 9, 9, true);
        if (number == null) return;
        if (chocAn.members.deleteMember(number)) Dialogs.show("Member deleted.");
        else Dialogs.show("Member does not exist.");
    }



    void addProvider() {
        String name = Dialogs.ask("Name", 1, 25, false);
        if (name == null) return;

        String number = Dialogs.ask("Provider number", 9, 9, true);
        if (number == null) return;
        if (chocAn.data.providers.findProvider(number) != null) 
        {
            Dialogs.show("Provider " + number + " already exists.");
            return;
        }

        Address address = askAddress();
        if (address == null) return;

        chocAn.providers.addProvider(new Provider(number, name, address));
        Dialogs.show("Provider added.");
    }

    void editProvider() {
        String number = Dialogs.ask("Provider number", 9, 9, true);
        if (number == null) return;
        Provider provider = chocAn.data.providers.findProvider(number);
        if (provider == null) 
        {
            Dialogs.show("Provider does not exist.");
            return;
        }

        Dialogs.show("Enter updated provider information.");
        String name = Dialogs.ask("New name", 1, 25, false);
        if (name == null) return;
        Address address = askAddress();
        if (address == null) return;

        chocAn.providers.modifyProvider(number, new Provider(number, name, address));
        Dialogs.show("Provider updated.");
    }

    void deleteProvider() {
        String number = Dialogs.ask("Provider number", 9, 9, true);
        if (number == null) return;
        if (chocAn.providers.deleteProvider(number)) Dialogs.show("Provider deleted.");
        else Dialogs.show("Provider does not exist.");
    }



    // same field limits as the Address class in the diagram, null if cancelled
    Address askAddress() {
        String street = Dialogs.ask("Address", 1, 25, false);
        if (street == null) return null;
        String city = Dialogs.ask("City", 1, 14, false);
        if (city == null) return null;
        String state = Dialogs.ask("State", 2, 2, false);
        if (state == null) return null;
        String zip = Dialogs.ask("ZIP code", 5, 5, true);
        if (zip == null) return null;
        return new Address(street, city, state.toUpperCase(), zip);
    }
}




// member add/edit/delete, saves to data/members.csv - Greyson Reynolds
class MemberController 
{
    MemberRepository members;
    ServiceRecordRepository records;

    MemberController(MemberRepository members, ServiceRecordRepository records) {
        this.members = members;
        this.records = records;
    }

    boolean addMember(Member member) {
        if (members.findMember(member.number()) != null) return false;
        members.save(member);
        return true;
    }

    boolean modifyMember(String memberId, Member member) {
        if (members.findMember(memberId) == null) return false;
        members.save(member);
        records.replaceMember(member);
        return true;
    }

    boolean deleteMember(String memberId) {
        if (members.findMember(memberId) == null) return false;
        members.delete(memberId);
        return true;
    }

    // used by AcmeInterface
    boolean changeMemberStatus(String memberId, boolean active) {
        Member member = members.findMember(memberId);
        if (member == null) return false;
        return modifyMember(memberId, new Member(member.number(), member.name(), active, member.address()));
    }
}




// provider add/edit/delete, saves to data/providers.csv - Greyson Reynolds
class ProviderController 
{
    ProviderRepository providers;
    ServiceRecordRepository records;

    ProviderController(ProviderRepository providers, ServiceRecordRepository records) {
        this.providers = providers;
        this.records = records;
    }

    boolean addProvider(Provider provider) {
        if (providers.findProvider(provider.number()) != null) return false;
        providers.save(provider);
        return true;
    }

    boolean modifyProvider(String providerId, Provider provider) {
        if (providers.findProvider(providerId) == null) return false;
        providers.save(provider);
        records.replaceProvider(provider);
        return true;
    }

    boolean deleteProvider(String providerId) {
        if (providers.findProvider(providerId) == null) return false;
        providers.delete(providerId);
        return true;
    }
}
