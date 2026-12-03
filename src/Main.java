import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class Main extends JFrame{

	
	public Main () {
		super("Runebound");
		setUndecorated(true);
		setExtendedState(JFrame.MAXIMIZED_BOTH);

		Game play = new Game();
		((Component) play).setFocusable(true);
		
		Color RoyalBlue = new Color(7,0,51);
		

		setBackground(RoyalBlue);
		
		
		getContentPane().add(play);
		
		addWindowListener(new WindowListener() {
			public void windowOpened(WindowEvent e) {
				play.createFile();
				play.readFile();
			}

			public void windowClosing(WindowEvent e) {
				play.writeToFile();
			}

			public void windowClosed(WindowEvent e) {
			}

			public void windowIconified(WindowEvent e) {
			}

			public void windowDeiconified(WindowEvent e) {
			}

			public void windowActivated(WindowEvent e) {
			}

			public void windowDeactivated(WindowEvent e) {
			}
		});

		setVisible(true);
		play.requestFocusInWindow();
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		
	}
	

	public static void main(String[] args) {
		Main run = new Main();
		

	}


}
