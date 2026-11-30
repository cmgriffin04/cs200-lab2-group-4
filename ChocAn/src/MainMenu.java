import javax.swing.*;
import java.awt.*;



// Main menu / skeleton - Parker Patton
public class MainMenu extends JFrame{
    Data data;
    ChocAnController chocAn;
    AcmeInterface acme;

    MainMenu(Data data) {
        super("CS200 Project4");
        this.data= data;
        this.chocAn= new ChocAnController(data);
        this.acme= new AcmeInterface(chocAn.members);

        JButton operatorButton= new JButton("operator login");
        JButton providerButton= new JButton("provider login");
        JButton managerButton= new JButton("manager login");
        JButton acmeButton= new JButton("acme membership update");

        operatorButton.addActionListener(e -> openOperatorTerminal());
        providerButton.addActionListener(e -> openProviderTerminal());
        managerButton.addActionListener(e -> openManagerTerminal());
        acmeButton.addActionListener(e -> acme.requestMembershipUpdate());

        JPanel buttons= new JPanel(new GridLayout(4, 1));
        buttons.add(operatorButton);
        buttons.add(providerButton);
        buttons.add(managerButton);
        buttons.add(acmeButton);

        add(buttons, BorderLayout.CENTER);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(300, 250);
        setLocationRelativeTo(null);
    }





    
    void openOperatorTerminal() {
        OperatorTerminal terminal= new OperatorTerminal(chocAn);
        if (terminal.authOperator()) terminal.setVisible(true);
    }

    void openProviderTerminal() {
        ProviderTerminal terminal= new ProviderTerminal(data, chocAn);
        if (terminal.authProvider()) terminal.setVisible(true);
    }







    void openManagerTerminal() {
        ManagerTerminal terminal= new ManagerTerminal(data, chocAn);
        if (terminal.authManager()) terminal.setVisible(true);
    }




    
    public static void main(String[] args) {
        new MainMenu(new Data()).setVisible(true);
    }

}



//AUTH  
class ChocAnController { 
    Data data;
    MemberController members;
    ProviderController providers;
    ProviderDirectory directory;

    ChocAnController(Data data) {
        this.data= data;
        this.members= new MemberController(data.members, data.records);
        this.providers= new ProviderController(data.providers, data.records);
        this.directory= new ProviderDirectory(data.services);
    }

    // manager ids are in data/managers.csv
    boolean verifyManager(String id){
        return data.managers.contains(id);
    }

    // operator ids are in data/operators.csv
    boolean verifyOperator(String id){
        return data.operators.contains(id);
    }

    // null if the provider number doesn't exist
    Provider verifyProvider(String id){
        return data.providers.findProvider(id);
    }

    // what the provider terminal displays when a member card is entered - Madison Walton
    String verifyMember(String id){
        Member member= data.members.findMember(id);
        if (member == null) return "Invalid number";
        if (!member.active()) return "Member suspended";
        return "Validated";
    }
}



// shared input dialogs for the terminals, every ask returns null if the user hit cancel
class Dialogs {

    // re-asks until the answer fits (like the console retry loops) - Greyson Reynolds
    // commas are rejected because every field ends up in a csv file
    static String ask(String label, int minLength, int maxLength, boolean digitsOnly) {
        String rule= minLength == maxLength ? "exactly " + maxLength : minLength + "-" + maxLength;
        while (true) {
            String answer= JOptionPane.showInputDialog(label + " (" + rule + (digitsOnly ? " digits):" : " characters):"));
            if (answer == null) return null;
            answer= answer.trim();

            if (answer.length() < minLength || answer.length() > maxLength)
                show(label + " must be " + rule + (digitsOnly ? " digits." : " characters.") + " Please retry.");
            else if (digitsOnly && !answer.chars().allMatch(Character::isDigit))
                show(label + " must only contain digits. Please retry.");
            else if (answer.contains(","))
                show(label + " can't contain commas. Please retry.");
            else
                return answer;
        }
    }

    // index of the clicked option, -1 if the window was closed
    static int menu(String title, String[] options) {
        UIManager.put("OptionPane.minimumSize", new java.awt.Dimension());
        return JOptionPane.showOptionDialog(null, null, title, 0, -1, null, options, null);
    }

    static boolean confirm(String message) {
        return JOptionPane.showConfirmDialog(null, message, "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    // monospaced so the report columns line up
    static void show(String message) {
        JTextArea text= new JTextArea(message);
        text.setEditable(false);
        text.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        // long reports (service history etc.) get a scrollbar instead of running off the screen
        if (text.getLineCount() > 30) {
            JScrollPane scroll= new JScrollPane(text);
            scroll.setPreferredSize(new Dimension(600, 500));
            JOptionPane.showMessageDialog(null, scroll);
        }
        else JOptionPane.showMessageDialog(null, text);
    }
}
