import javax.swing.*;
import java.awt.*;




public class MainMenu extends JFrame{
    Data data;
    ChocAnController chocAn;

    MainMenu(Data data) {
        super("CS200 Project4");
        this.data= data;
        this.chocAn= new ChocAnController(data);

        JButton operatorButton= new JButton("operator login");
        JButton providerButton= new JButton("provider login");
        JButton managerButton= new JButton("manager login");

        operatorButton.addActionListener(e -> openOperatorTerminal());
        providerButton.addActionListener(e -> openProviderTerminal());
        managerButton.addActionListener(e -> openManagerTerminal());

        JPanel buttons= new JPanel(new GridLayout(3, 1));
        buttons.add(operatorButton);
        buttons.add(providerButton);
        buttons.add(managerButton);

        add(buttons, BorderLayout.CENTER);

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(300, 200);
        setLocationRelativeTo(null);
    }





    
    void openOperatorTerminal() {
                JOptionPane.showMessageDialog(null, "operator not impllemented");
    }

    void openProviderTerminal() {
        JOptionPane.showMessageDialog(null, "provider not impllemented");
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
// add verifyOperator, verifyProvider, etc. here
class ChocAnController { 
    Data data;

    ChocAnController(Data data) {
        this.data= data;
    }

    // manager ids are in data/managers.csv
    boolean verifyManager(String id){
        return data.managers.contains(id);
    }
}
