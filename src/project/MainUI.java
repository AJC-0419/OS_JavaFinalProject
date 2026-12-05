package project;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.*;


public class MainUI {
	private JFrame f;
	private JPanel mainPanel, p1, p2, p3,p4,p6,p7;
	private JLabel l1,l2;
	private JButton bSJF,bSRTF, bLOOK, bSSTF, bAbout, bExit;
	public Dimension size = new Dimension(80,20);
	public Dimension buttonSouthSize = new Dimension(120,30);
	public MainUI() {
	f = new JFrame ("Main Menu");
	mainPanel = new JPanel();
	p1= new JPanel ();
	p2 = new JPanel();
	p3 = new JPanel();
	p4 = new JPanel();
	p6 = new JPanel();
	p7 = new JPanel();
	bSJF = new JButton ("SJF"); 
	bSRTF = new JButton("SRTF");
	bLOOK = new JButton ("LOOK"); 
	bSSTF = new JButton("SSTF");
	bAbout = new JButton("About");
	bExit = new JButton("Exit");
	
	bSJF.setPreferredSize(size);
	bSRTF.setPreferredSize(size);
	bLOOK.setPreferredSize(size);
	bSSTF.setPreferredSize(size);
	bAbout.setPreferredSize(buttonSouthSize);
	bExit.setPreferredSize(buttonSouthSize);
	l1 = new JLabel ("CPU Scheduling"); 
	l2 = new JLabel ("Disk Scheduling"); 

	}
	public void startMainApp() {
        f.setLayout(null);
        f.setSize(340, 320);
        f.setResizable(false);
        mainPanel.setBounds(10, 35, 300,300);
        GridLayout design = new GridLayout(3,2);
        design.setHgap(10);
        design.setVgap(10);
        mainPanel.setLayout(design);
        p1.add(l1);
        mainPanel.add(p1);
        p2.add(bSJF);
        p2.add(bSRTF);
        mainPanel.add(p2);
        p3.add(l2);
        mainPanel.add(p3);
        p4.add(bLOOK);
        p4.add(bSSTF);
        mainPanel.add(p4);
        p7.setLayout(new FlowLayout(FlowLayout.LEFT));
        p7.add(bAbout); 
        bAbout.addActionListener(e->{
        	f.dispose();
        	aboutPage about = new aboutPage();
        	about.startAboutPage();
        });
        mainPanel.add(p7);
        p6.setLayout(new FlowLayout(FlowLayout.RIGHT));
        bExit.addActionListener(e ->{f.dispose();});
        p6.add(bExit);        
        mainPanel.add(p6);
       
        f.add(mainPanel);
        f.setVisible(true);
    }
	public class aboutPage{
		private JFrame f;
		private JPanel mainPanel, p1, p2, p3,p4,p5,p6,p7;
		private JLabel l1,l2,l3,l4;
		private JButton back;
		public aboutPage() {
			
			f = new JFrame("About");
			mainPanel = new JPanel();
			p1= new JPanel ();
			p2 = new JPanel();
			p3 = new JPanel();
			p4 = new JPanel();
			p5 = new JPanel (); 
			l1 = new JLabel ("Group Number"); 
			l2 = new JLabel ("Members"); 
			l3 = new JLabel ("1"); 
			l4 = new JLabel ("<html>Aaron Josh Cabasis - Leader <br>"
					+ "Alyssa Pauline Noche - Documentation <br> Jared Andre Carreon - Testing "
					+ " <br>Karl Johann Trillana - Video </html>"); 
			back = new JButton("Back");
		}
		public void startAboutPage() {
			    f.setLayout(null);

		        f.setResizable(false);
		        f.setSize(540, 300);
		        mainPanel.setBounds(10, 35, 500, 220);
		        GridLayout design = new GridLayout(3,2);

		        mainPanel.setLayout(design);
		        p1.add(l1);
		        p2.add(l3);
		        mainPanel.add(p1);
		        mainPanel.add(p3);
		        p3.add(l2);
		        p4.add(l4);
		        p5.setLayout(new FlowLayout(FlowLayout.CENTER));
		        back.setPreferredSize(buttonSouthSize);
		        back.addActionListener(e ->{
		        	f.dispose();
		        	MainUI app = new MainUI();
		    		app.startMainApp();
		        });
		        p5.add(back);
		        p5.setBounds(10, 190, 500, 45);  
		        mainPanel.add(p2);
		        mainPanel.add(p4);
		        
		        f.add(mainPanel);
		        f.add(p5);
		        f.setVisible(true);
		} 
	}	
	
	public static void main(String[] args) {
		MainUI app = new MainUI();
		app.startMainApp();

	}
}
