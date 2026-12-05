package project;
import java.awt.*;

public class MainAct {
	private Frame f;
	private Panel mainPanel, p1, p2, p3,p4,p5,p6,p7,p8;
	private Label l1,l2,l3,l4,l5,l6,l7;
	private TextField tf1,tf2, tf3,tf5, tf6, tf7;
	private Button bAccept,bDecline;
	private Checkbox che;
	public MainAct() {
	f = new Frame ();
	mainPanel = new Panel();
	p1= new Panel ();
	p2 = new Panel();
	p3 = new Panel();
	p4 = new Panel();
	p5 = new Panel();
	p6 = new Panel();
	p7 = new Panel();
	p8 = new Panel();
	bAccept = new Button ("Accept"); 
	bDecline = new Button("Cancel");
	che = new Checkbox();
	l1 = new Label ("First name "); 
	l2 = new Label ("Last name "); 
	l3 = new Label ("Birth date ");
	l4 = new Label ("Higher education      ");
	l5 = new Label ("Age ");
	l6 = new Label ("SSN ");
	l7 = new Label ("Remarks ");
	tf1 = new TextField("John",18); 
	tf2 = new TextField("Smith",18); 
	tf3 = new TextField("21-03-1973",18);
	tf5 = new TextField("34",18);
	tf6 = new TextField("1234567890",18);
	tf7 = new TextField();
	}
	public void startApp() {
        f.setLayout(null);
        f.setSize(340, 320);
        f.setResizable(false);
        mainPanel.setBounds(10, 35, 330, 300);
        p1.setLayout(new FlowLayout(FlowLayout.CENTER, 50,2));
        p1.add(l1); p1.add(tf1);
        mainPanel.add(p1);
        
        p2.setLayout(new FlowLayout(FlowLayout.CENTER, 50,2));
        p2.add(l2); p2.add(tf2);
        mainPanel.add(p2);
        
        p3.setLayout(new FlowLayout(FlowLayout.CENTER, 55,2));
        p3.add(l3); p3.add(tf3);
        mainPanel.add(p3);
        
        p4.setLayout(new BorderLayout());
        p4.setPreferredSize(new Dimension(290,20));
        p4.add(l4, BorderLayout.WEST); p4.add(che);
        che.setState(true);
        mainPanel.add(p4);
        
        p5.setLayout(new FlowLayout(FlowLayout.CENTER, 83,2));
        p5.add(l5); p5.add(tf5);
        mainPanel.add(p5);
        
        p6.setLayout(new FlowLayout(FlowLayout.CENTER, 80,2));
        p6.add(l6); p6.add(tf6);
        mainPanel.add(p6);
        
        p7.setLayout(new FlowLayout(FlowLayout.CENTER, 55,2));
        tf7.setPreferredSize(new Dimension (170, 40));
        p7.add(l7); 
        p7.add(tf7);
        mainPanel.add(p7);
      
        p8.setLayout(new FlowLayout(FlowLayout.RIGHT, 13, 5));
        p8.add(bAccept);
        p8.add(bDecline);
        bAccept.setPreferredSize(new Dimension(77,20));
        bDecline.setPreferredSize(new Dimension(77,20));
        p8.setPreferredSize(new Dimension (310,200));
        mainPanel.add(p8);
        f.add(mainPanel, BorderLayout.CENTER);
        f.setVisible(true);
    }
	public static void main(String[] args) {
		MainAct app = new MainAct();
		app.startApp();
	}
}
