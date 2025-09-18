// Author - Vierra Gangle
// Defines the contents of each cell
public class Cell {
	private boolean available;
	private char color; // r=red, y=yellow, l=lucky, o=open
	private char prevColor; // previous color, used for undo()
	
	// Initializes a new cell with no color
	public Cell() {
		this.available = true;
		this.color = 'o';
		this.prevColor = 'o';
	}
	
	// changes color to red
	public void becomeRed() {
		this.prevColor = color;
		this.color = 'r';
	}
	
	// changes color to yellow
	public void becomeYellow() {
		this.prevColor = color;
		this.color = 'y';
	}
	
	// changes color to lucky
	public void becomeLucky() {
		this.prevColor = color;
		this.color = 'l';
	}
	
	// changes color to open (empty cell)
	public void becomeOpen() {
		this.prevColor = color;
		this.color = 'o';
	}
	
	public void undo() {
		this.color = this.prevColor;
		this.prevColor = 'o';
	}
	
	// returns cell color
	public char getColor() {
		return this.color;
	}
	
	// returns availability
	public boolean getAvailability() {
		return available;
	}
}
