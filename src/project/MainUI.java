package project;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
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
		f.setLocationRelativeTo(null);
		f.setSize(340, 320);
		f.setResizable(false);
		mainPanel.setBounds(10, 35, 300, 300);
		GridLayout design = new GridLayout(3, 2);
		design.setHgap(10);
		design.setVgap(10);
		mainPanel.setLayout(design);
		p1.add(l1);
		mainPanel.add(p1);
		p2.add(bSJF);
		bSJF.addActionListener(e -> {
			AlgoPopup SJF = new AlgoPopup(1);
			SJF.startAlgoPopup();
		});
		p2.add(bSRTF);
		bSRTF.addActionListener(e -> {
			AlgoPopup SRTF = new AlgoPopup(2);
			SRTF.startAlgoPopup();
		});
		mainPanel.add(p2);
		p3.add(l2);
		mainPanel.add(p3);
		p4.add(bLOOK);
		bLOOK.addActionListener(e -> {
			Algo2 LOOK = new Algo2(1);
			LOOK.startAlgo2();
		});
		p4.add(bSSTF);
		bSSTF.addActionListener(e -> {
			Algo2 SSTF = new Algo2(2);
			SSTF.startAlgo2();
		});
		mainPanel.add(p4);
		p7.setLayout(new FlowLayout(FlowLayout.LEFT));
		p7.add(bAbout);
		bAbout.addActionListener(e -> {
			f.dispose();
			aboutPage about = new aboutPage();
			about.startAboutPage();
		});
		mainPanel.add(p7);
		p6.setLayout(new FlowLayout(FlowLayout.RIGHT));
		bExit.addActionListener(e -> { f.dispose(); });
		p6.add(bExit);
		mainPanel.add(p6);

		f.add(mainPanel);
		f.setVisible(true);
	}

	public class aboutPage {
		private JFrame f;
		private JPanel mainPanel, p1, p2, p3, p4, p5;
		private JLabel l1, l2, l3, l4;
		private JButton back;

		public aboutPage() {
			f = new JFrame("About");
			mainPanel = new JPanel();
			p1 = new JPanel();
			p2 = new JPanel();
			p3 = new JPanel();
			p4 = new JPanel();
			p5 = new JPanel();
			l1 = new JLabel("Group Number");
			l2 = new JLabel("Members");
			l3 = new JLabel("1");
			l4 = new JLabel("<html>Aaron Josh Cabasis - Leader <br>"
					+ "Alyssa Pauline Noche - Documentation <br> Jared Andre Carreon - Testing "
					+ "	<br>Karl Johann Trillana - Video </html>");
			back = new JButton("Back");
		}

		public void startAboutPage() {
			f.setLayout(null);
			f.setLocationRelativeTo(null);
			f.setResizable(false);
			f.setSize(540, 300);
			mainPanel.setBounds(10, 35, 500, 220);
			GridLayout design = new GridLayout(3, 2);

			mainPanel.setLayout(design);
			p1.add(l1);
			p2.add(l3);
			mainPanel.add(p1);
			mainPanel.add(p3);
			p3.add(l2);
			p4.add(l4);
			p5.setLayout(new FlowLayout(FlowLayout.CENTER));
			back.setPreferredSize(buttonSouthSize);
			back.addActionListener(e -> {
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

	public class AlgoPopup {
		 private static JFrame openPopup;  

		    private JFrame f;
		    private JPanel mainPanel, p1, p2;
		    private JLabel l1;
		    private JTextField t1;
		    private JButton b1;

		    public AlgoPopup(int choice) {
		        if (openPopup != null) {      
		            openPopup.dispose();
		        }

		        f = new JFrame("Processes");
		        openPopup = f;                

		        mainPanel = new JPanel(new GridLayout(2, 1));
		        p1 = new JPanel();
		        p2 = new JPanel();

		        l1 = new JLabel("Number of processes:");
		        t1 = new JTextField(10);
		        b1 = new JButton("Submit");

		        b1.addActionListener(e -> {
		            try {
		                int n = Integer.parseInt(t1.getText().trim());
		                if (n < 4) {
		                    JOptionPane.showMessageDialog(f, "Invalid! Enter a number of at least 4.",
		                            "Invalid", JOptionPane.ERROR_MESSAGE);
		                }
		                else if (n > 20) {
		                    JOptionPane.showMessageDialog(f, "Invalid! Enter a number not exceeding 20.",
		                            "Invalid", JOptionPane.ERROR_MESSAGE);
		                }
		                else {
		                    f.dispose();
		                    if (choice == 1) {
		                        Algo1 SJF = new Algo1(n, choice);
		                        SJF.startAlgo1();
		                    } else {
		                        Algo1 SRTF = new Algo1(n, choice);
		                        SRTF.startAlgo1();
		                    }
		                }
		            } catch (NumberFormatException ex) {
		                JOptionPane.showMessageDialog(f, "Invalid! Enter a valid number.",
		                        "Invalid", JOptionPane.ERROR_MESSAGE);
		            }
		        });
		    }


		public void startAlgoPopup() {
			f.setLocationRelativeTo(null);
			f.setLayout(null);
			mainPanel.setBounds(0, 0, 300, 150);
			f.setResizable(false);
			p1.add(l1);
			p1.add(t1);
			p2.add(b1);

			mainPanel.add(p1);
			mainPanel.add(p2);

			f.add(mainPanel);
			f.setSize(300, 150);
			f.setVisible(true);
		}
	}

	public class Algo1 {
	    private JFrame f;
	    private JPanel mainPanel, headerPanel, submitPanel;
	    private JPanel[] rows;
	    private JLabel l1, l2, l3;
	    private JTextField[] pid, at, bt;
	    private JButton b1, b2, b3;   
	    private int n;
	    private int choice;

	    public Algo1(int n, int choice) {
	        this.n = n;
	        this.choice = choice;
	        String title = (choice == 1) ? "Process Details - SJF" : "Process Details - SRTF";
	        f = new JFrame(title);
	        mainPanel = new JPanel(new GridLayout(n + 2, 1));
	        headerPanel = new JPanel(new GridLayout(1, 3));
	        submitPanel = new JPanel();

	        l1 = new JLabel("PID", SwingConstants.CENTER);
	        l2 = new JLabel("Arrival Time", SwingConstants.CENTER);
	        l3 = new JLabel("Burst Time", SwingConstants.CENTER);
	        b1 = new JButton("Submit");
	        b2 = new JButton("Reset");
	        b3 = new JButton("Load Sample Data");  

	        rows = new JPanel[n];
	        pid = new JTextField[n];
	        at = new JTextField[n];
	        bt = new JTextField[n];
	        JTextField[][] grid = new JTextField[n][3];

	        for (int i = 0; i < n; i++) {
	            rows[i] = new JPanel(new GridLayout(1, 3, 5, 5));
	            pid[i] = new JTextField(8);
	            at[i] = new JTextField(8);
	            bt[i] = new JTextField(8);

	            grid[i][0] = pid[i];
	            grid[i][1] = at[i];
	            grid[i][2] = bt[i];

	            rows[i].add(pid[i]);
	            rows[i].add(at[i]);
	            rows[i].add(bt[i]);
	        }

	        setupNavigation(grid);

	        b1.addActionListener(e -> {
	            if (choice == 1) {
	                runSJFScheduler(pid, at, bt, f);
	            } else {
	                runSRTFScheduler(pid, at, bt, f);
	            }
	        });
	        b2.addActionListener(e -> resetFields());
	        b3.addActionListener(e -> loadSampleData());
	    }

	    private void focusCell(JTextField[][] grid, int r, int c) {
	        JTextField target = grid[r][c];
	        target.requestFocusInWindow();
	        target.selectAll();
	        target.scrollRectToVisible(new Rectangle(0, 0, target.getWidth(), target.getHeight()));
	    }

	    private void setupNavigation(JTextField[][] grid) {
	        for (int r = 0; r < n; r++) {
	            for (int c = 0; c < 3; c++) {
	                final int row = r;
	                final int col = c;
	                JTextField field = grid[row][col];

	                field.addKeyListener(new KeyAdapter() {
	                    @Override
	                    public void keyPressed(KeyEvent e) {
	                        int code = e.getKeyCode();
	                        String text = field.getText();
	                        boolean allSelected = !text.isEmpty()
	                                && field.getSelectionStart() == 0
	                                && field.getSelectionEnd() == text.length();

	                        if (code == KeyEvent.VK_ENTER) {
	                            e.consume();
	                            if (col < 2) {
	                                focusCell(grid, row, col + 1);
	                            } else if (row < n - 1) {
	                                focusCell(grid, row + 1, 0);
	                            } else {
	                                b1.doClick();
	                            }
	                        } else if (code == KeyEvent.VK_RIGHT
	                                && (allSelected || field.getCaretPosition() == text.length())) {
	                            e.consume();
	                            if (col < 2) {
	                                focusCell(grid, row, col + 1);
	                            } else if (row < n - 1) {
	                                focusCell(grid, row + 1, 0);
	                            }
	                        } else if (code == KeyEvent.VK_LEFT
	                                && (allSelected || field.getCaretPosition() == 0)) {
	                            e.consume();
	                            if (col > 0) {
	                                focusCell(grid, row, col - 1);
	                            } else if (row > 0) {
	                                focusCell(grid, row - 1, 2);
	                            }
	                        } else if (code == KeyEvent.VK_DOWN && row < n - 1) {
	                            e.consume();
	                            focusCell(grid, row + 1, col);
	                        } else if (code == KeyEvent.VK_UP && row > 0) {
	                            e.consume();
	                            focusCell(grid, row - 1, col);
	                        }
	                    }
	                });
	            }
	        }
	    }

	    private void resetFields() {
	        for (int i = 0; i < n; i++) {
	            pid[i].setText("");
	            at[i].setText("");
	            bt[i].setText("");
	        }
	    }

	    private void loadSampleData() {
	        for (int i = 0; i < n && i < SampleData.PID.length; i++) {
	            pid[i].setText("" + SampleData.PID[i]);
	            at[i].setText("" + SampleData.AT[i]);
	            bt[i].setText("" + SampleData.BT[i]);
	        }
	    }

	    public void startAlgo1() {
	        f.setLocationRelativeTo(null);
	        headerPanel.add(l1);
	        headerPanel.add(l2);
	        headerPanel.add(l3);
	        mainPanel.add(headerPanel);

	        for (int i = 0; i < n; i++) {
	            mainPanel.add(rows[i]);
	        }

	        submitPanel.add(b1);
	        submitPanel.add(b2);
	        if (n == 5) {
	        	submitPanel.add(b3);   
	        }       
	        mainPanel.add(submitPanel);

	        f.add(new JScrollPane(mainPanel));
	        f.setSize(400, 400);
	        f.setLocationRelativeTo(null);
	        f.setVisible(true);
	        pid[0].requestFocusInWindow();
	    }
	}

	private List<ProcessInfo> parseProcesses(JTextField[] pidFields, JTextField[] atFields, JTextField[] btFields, JFrame parent) {
		try {
			List<ProcessInfo> procList = new ArrayList<>();
			List<String> seenPids = new ArrayList<>();

			for (int i = 0; i < pidFields.length; i++) {
				int rowNum = i + 1;
				String pText = pidFields[i].getText().trim();
				String aText = atFields[i].getText().trim();
				String bText = btFields[i].getText().trim();

				if (pText.isEmpty() || aText.isEmpty() || bText.isEmpty()) {
					JOptionPane.showMessageDialog(parent,
							"Row " + rowNum + " is incomplete. Fill in PID, Arrival Time, and Burst Time.",
							"Invalid Input",
							JOptionPane.ERROR_MESSAGE);
					return null;
				}

				int a = Integer.parseInt(aText);
				int b = Integer.parseInt(bText);

				if (a < 0 || b < 1) {
					JOptionPane.showMessageDialog(parent,
							"Row " + rowNum + ": Arrival Time >= 0 and Burst Time >= 1.",
							"Invalid Input",
							JOptionPane.ERROR_MESSAGE);
					return null;
				}

				String normalizedPid = pText.toUpperCase();
				if (seenPids.contains(normalizedPid)) {
					JOptionPane.showMessageDialog(parent,
							"Row " + rowNum + ": PID " + pText + " is already used.",
							"Duplicate PID",
							JOptionPane.ERROR_MESSAGE);
					return null;
				}

				seenPids.add(normalizedPid);
				procList.add(new ProcessInfo(pText, a, b));
			}

			return procList;
		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(parent,
					"Please enter valid whole numbers for Arrival Time and Burst Time.",
					"Format Error",
					JOptionPane.ERROR_MESSAGE);
			return null;
		}
	}

	private void runSJFScheduler(JTextField[] pidFields, JTextField[] atFields, JTextField[] btFields, JFrame parent) {
		List<ProcessInfo> procList = parseProcesses(pidFields, atFields, btFields, parent);
		if (procList == null) {
			return;
		}

		CPUSched scheduler = new SJF();
		ScheduleResult result = scheduler.schedule(procList);

		CPUSchedUI out = new CPUSchedUI("SJF Results", result);
		out.startResult();
	}

	private void runSRTFScheduler(JTextField[] pidFields, JTextField[] atFields, JTextField[] btFields, JFrame parent) {
		List<ProcessInfo> procList = parseProcesses(pidFields, atFields, btFields, parent);
		if (procList == null) {
			return;
		}

		CPUSched scheduler = new SRTF();
		ScheduleResult result = scheduler.schedule(procList);

		CPUSchedUI out = new CPUSchedUI("SRTF Results", result);
		out.startResult();
	}

	public class Algo2 {
	    private static JFrame openWindow;

	    private JFrame f;
	    private JPanel mainPanel, p1, p2, p3, p4, submitPanel;
	    private JLabel l1, l2, l3, l4;
	    private JTextField t1, t2, t3;
	    private JComboBox<String> dir;
	    private JButton b1, b2, b3;  
	    private int choice;

	    public Algo2(int n) {
	        if (openWindow != null) {
	            openWindow.dispose();
	        }

	        this.choice = n;
	        String title = (choice == 1) ? "Disk Scheduling - LOOK Algorithm" : "Disk Scheduling - SSTF Algorithm";
	        f = new JFrame(title);
	        openWindow = f;

	        mainPanel = new JPanel();
	        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
	        p1 = new JPanel();
	        p2 = new JPanel();
	        p3 = new JPanel();
	        p4 = new JPanel();
	        submitPanel = new JPanel();
	        l1 = new JLabel("Initial head position:");
	        l2 = new JLabel("Disk size (cylinders):");
	        l3 = new JLabel("Initial direction:");
	        l4 = new JLabel("Cylinder Sequence (Comma-separated):");
	        l4.setAlignmentX(JComponent.CENTER_ALIGNMENT);

	        t1 = new JTextField(8);
	        t2 = new JTextField(8);
	        t3 = new JTextField(25);
	        dir = new JComboBox<>(new String[]{"Left", "Right"});
	        b1 = new JButton("Submit");
	        b2 = new JButton("Reset");
	        b3 = new JButton("Load Sample Data");   

	        b1.addActionListener(e -> {
	            if (choice == 1) {
	                runLookScheduler();
	            }
	            else {
	                runSSTFScheduler();
	            }
	        });
	        b2.addActionListener(e -> resetFields());
	        b3.addActionListener(e -> loadSampleData());  
	    }
		private void runLookScheduler() {
			try {
				int head = Integer.parseInt(t1.getText().trim());
				int diskSize = Integer.parseInt(t2.getText().trim());
				boolean movingRight = "Right".equals(dir.getSelectedItem());

				if (diskSize <= 0 || diskSize > LOOK.MAX_LIMIT || head < 0 || head > LOOK.MAX_LIMIT) {
					JOptionPane.showMessageDialog(f,
							"Disk size must be 1 to " + LOOK.MAX_LIMIT + " and head must be 0 to " + LOOK.MAX_LIMIT + ".",
							"Invalid Input",
							JOptionPane.ERROR_MESSAGE);
					return;
				}

				String[] parts = t3.getText().split(",");
				List<Integer> cylList = new ArrayList<>();
				for (String item : parts) {
					String trimmed = item.trim();
					if (!trimmed.isEmpty()) {
						int cyl = Integer.parseInt(trimmed);
						if (cyl < 0 || cyl >= diskSize) {
							JOptionPane.showMessageDialog(f,
									"Cylinder " + cyl + " is out of bounds (0 to " + (diskSize - 1) + ").",
									"Invalid Cylinder",
									JOptionPane.ERROR_MESSAGE);
							return;
						}
						cylList.add(cyl);
					}
				}

				if (cylList.isEmpty()) {
					JOptionPane.showMessageDialog(f,
							"Please enter at least one valid cylinder number.",
							"Empty Sequence",
							JOptionPane.WARNING_MESSAGE);
					return;
				}

				DISKSched scheduler = new LOOK(null, diskSize);
				DiskResult result = scheduler.schedule(head, diskSize, movingRight, cylList);

				LOOK visualizer = new LOOK(result, diskSize);
				visualizer.startDraw();

			} catch (NumberFormatException ex) {
				JOptionPane.showMessageDialog(f,
						"Please enter valid integers for head, disk size, and cylinder sequence.",
						"Format Error",
						JOptionPane.ERROR_MESSAGE);
			}
			
		}
		
		private void runSSTFScheduler() {
			try {
				int head = Integer.parseInt(t1.getText().trim());
				int diskSize = Integer.parseInt(t2.getText().trim());
				boolean movingRight = "Right".equals(dir.getSelectedItem());

				if (diskSize <= 0 || diskSize > SSTF.MAX_LIMIT || head < 0 || head > SSTF.MAX_LIMIT) {
					JOptionPane.showMessageDialog(f,
							"Disk size must be 1 to " + SSTF.MAX_LIMIT + " and head must be 0 to " + SSTF.MAX_LIMIT + ".",
							"Invalid Input",
							JOptionPane.ERROR_MESSAGE);
					return;
				}

				String[] parts = t3.getText().split(",");
				List<Integer> cylList = new ArrayList<>();
				for (String item : parts) {
					String trimmed = item.trim();
					if (!trimmed.isEmpty()) {
						int cyl = Integer.parseInt(trimmed);
						if (cyl < 0 || cyl >= diskSize) {
							JOptionPane.showMessageDialog(f,
									"Cylinder " + cyl + " is out of bounds (0 to " + (diskSize - 1) + ").",
									"Invalid Cylinder",
									JOptionPane.ERROR_MESSAGE);
							return;
						}
						cylList.add(cyl);
					}
				}

				if (cylList.isEmpty()) {
					JOptionPane.showMessageDialog(f,
							"Please enter at least one valid cylinder number.",
							"Empty Sequence",
							JOptionPane.WARNING_MESSAGE);
					return;
				}

				DISKSched scheduler = new SSTF(null, diskSize);
				DiskResult result = scheduler.schedule(head, diskSize, movingRight, cylList);

				SSTF visualizer = new SSTF(result, diskSize);
				visualizer.startDraw();

			} catch (NumberFormatException ex) {
				JOptionPane.showMessageDialog(f,
						"Please enter valid integers for head, disk size, and cylinder sequence.",
						"Format Error",
						JOptionPane.ERROR_MESSAGE);
			}
		}
		
		  private void resetFields() {
		        t1.setText("");
		        t2.setText("");
		        t3.setText("");
		        dir.setSelectedIndex(0);
		    }

		  private void loadSampleData() {
		        t1.setText(SampleData.HEAD);
		        t2.setText(SampleData.DISK_SIZE);
		        t3.setText(SampleData.QUEUE);
		    }

		    public void startAlgo2() {
		        f.setResizable(false);
		        p1.add(l1);
		        p1.add(t1);
		        p2.add(l2);
		        p2.add(t2);
		        p3.add(l3);
		        p3.add(dir);
		        p4.add(t3);
		        submitPanel.add(b1);
		        submitPanel.add(b2);
		        submitPanel.add(b3);  
		        mainPanel.add(p1);
		        mainPanel.add(p2);
		        if (choice == 1) {
		            mainPanel.add(p3);
		        }
		        mainPanel.add(l4);
		        mainPanel.add(p4);
		        mainPanel.add(submitPanel);

		        f.add(mainPanel);
		        f.setSize(450, 300);
		        f.setLocationRelativeTo(null);
		        f.setVisible(true);
		    }
		}
	
	public static void main(String[] args) {
		MainUI app = new MainUI();
		app.startMainApp();
	}
}