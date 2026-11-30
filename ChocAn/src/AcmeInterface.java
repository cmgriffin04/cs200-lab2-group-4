import java.util.*;


// one status change sent by Acme Accounting Services - Christian Griffin
record MembershipUpdate(String memberId, boolean active) {}



// Acme sends membership updates (paid up / suspended) here - Christian Griffin
class AcmeInterface 
{
    MemberController members;
    List<MembershipUpdate> membershipUpdates = new ArrayList<>();

    AcmeInterface(MemberController members) {
        this.members = members;
    }

    // Receive membership updates
    void receiveMembershipUpdate(MembershipUpdate update) {
        membershipUpdates.add(update);
    }

    // Retrieve membership updates (returns a copy, like C++)
    List<MembershipUpdate> getMembershipUpdates() {
        return new ArrayList<>(membershipUpdates);
    }

    // Process membership updates, returns what happened to each one
    String processMembershipUpdates() {
        String results = "";
        for (MembershipUpdate update : membershipUpdates) 
        {
            String status = update.active() ? "Active" : "Suspended";
            if (members.changeMemberStatus(update.memberId(), update.active())) 
                results += "Member " + members.members.findMember(update.memberId()).name()
                        + " status changed to " + status + ".\n";
            else 
                results += "Member " + update.memberId() + " was not found.\n";
        }
        membershipUpdates.clear();
        return results;
    }

    // the "acme membership update" button on the main menu
    void requestMembershipUpdate() {
        String memberId = Dialogs.ask("Member number", 9, 9, true);
        if (memberId == null) return;
        int choice = Dialogs.menu("New status for " + memberId, new String[] {"active", "suspended"});
        if (choice < 0) return;

        receiveMembershipUpdate(new MembershipUpdate(memberId, choice == 0));
        Dialogs.show(processMembershipUpdates());
    }
}
