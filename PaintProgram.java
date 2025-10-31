import java.awt.event.*;
import java.util.*;
import java.awt.*;
import java.awt.image.*;
import javax.swing.*;
import javax.swing.event.*;
import java.io.*;
import javax.imageio.*;
import javax.swing.filechooser.FileFilter;
import javax.swing.filechooser.FileNameExtensionFilter;

public class PaintProgram extends JPanel implements MouseMotionListener, MouseListener, ActionListener, AdjustmentListener, ChangeListener
{
	private ArrayList<ArrayList<Point>> lines;
	private ArrayList<Shape> shapes;
	private Stack<Shape> undoShapes;
	private ArrayList<Point> points;
	private Stack<ArrayList<Point>> undoLines;
	private Stack<String> commandOrder;
	private Stack<String> undoCommandOrder;
	JFrame frame;
	JMenuBar bar;
	JMenu menu, file;
	JScrollBar sizeB;
	JMenuItem save, open;
	JMenuItem [] colorOptions;
	JButton freeLineOption, rectOption, ovalOption;
	JButton undo, redo;
	boolean freeLineOn = true, rectangleOn= false;
	int currX = 0, currY = 0, currWidth = 0, currHeight = 0;
	boolean first = true;
	Shape currentShape;
	Color[] colors;
	Color currentColor;
	JColorChooser colorChooser;
	int stylusSize;
	ImageIcon undoImg, redoImg, freeLineImg, rectImg;
	boolean inColorMenu=false;
	JFileChooser fileChooser;
	BufferedImage loadedImage;

	public PaintProgram()
	{

		shapes = new ArrayList<>();
		points=new ArrayList<Point>();
		lines = new ArrayList<ArrayList<Point>>();
		undoLines = new Stack<ArrayList<Point>>();
		undoShapes = new Stack<Shape>();
		commandOrder = new Stack<String>();
		undoCommandOrder = new Stack<String>();
		frame=new JFrame("Paint Program");
		frame.add(this);
		bar = new JMenuBar();
		file=new JMenu("File");
		save = new JMenuItem("Save");
		open = new JMenuItem("Open");
		save.addActionListener(this);
		open.addActionListener(this);
		file.add(save);
		file.add(open);
		menu = new JMenu("Colors");
		colorOptions = new JMenuItem[7];
		colors=new Color[]{Color.RED, Color.ORANGE, Color.YELLOW, Color.GREEN, Color.BLUE, Color.MAGENTA, Color.WHITE};
		currentColor = colors[0];
		menu.setLayout(new GridLayout(1,7));
		for(int i = 0; i < 7; i++)
		{
			colorOptions[i] = new JMenuItem();
			colorOptions[i].addActionListener(this);
			colorOptions[i].putClientProperty("colorIndex", i);
			colorOptions[i].setBackground(colors[i]);
			colorOptions[i].setPreferredSize(new Dimension(80,40));
			menu.add(colorOptions[i]);
		}
		colorChooser=new JColorChooser();
		colorChooser.getSelectionModel().addChangeListener(this);
		menu.add(colorChooser);


		sizeB = new JScrollBar(JScrollBar.HORIZONTAL, 1, 0, 1, 50);
		sizeB.addAdjustmentListener(this);

		freeLineImg = new ImageIcon("FreeLine.png");
		freeLineImg = new ImageIcon(freeLineImg.getImage().getScaledInstance(20,20, Image.SCALE_SMOOTH));
		freeLineOption = new JButton();
		freeLineOption.setIcon(freeLineImg);
		freeLineOption.setFocusPainted(false);
		rectImg = new ImageIcon("rectangle.png");
		rectImg = new ImageIcon(rectImg.getImage().getScaledInstance(20,20, Image.SCALE_SMOOTH));
		rectOption = new JButton();
		rectOption.setIcon(rectImg);
		rectOption.setFocusPainted(false);
		freeLineOption.addActionListener(this);
		rectOption.addActionListener(this);

		undo = new JButton();
		undo.addActionListener(this);
		undoImg = new ImageIcon("undo.png");
		undoImg = new ImageIcon(undoImg.getImage().getScaledInstance(20,20, Image.SCALE_SMOOTH));
		undo.setIcon(undoImg);
		undo.setFocusPainted(false);
		redo = new JButton();
		redo.addActionListener(this);
		redoImg = new ImageIcon("redo.png");
		redoImg = new ImageIcon(redoImg.getImage().getScaledInstance(20,20, Image.SCALE_SMOOTH));
		redo.setIcon(redoImg);
		redo.setFocusPainted(false);

		String currDir = System.getProperty("user.dir");
		fileChooser = new JFileChooser(currDir);

		bar.add(file);
		bar.add(menu);
		bar.add(freeLineOption);
		bar.add(rectOption);
		bar.add(undo);
		bar.add(redo);
		bar.add(sizeB);
		frame.setSize(1000, 600);
		this.addMouseMotionListener(this);
		this.addMouseListener(this);
		frame.add(bar, BorderLayout.NORTH);
		frame.setVisible(true);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

		stylusSize = 1;

	}

	public void paintComponent(Graphics g)
	{
		super.paintComponent(g);
		g.setColor(Color.BLACK);
		g.fillRect(0, 0, frame.getWidth(), frame.getHeight());
		Graphics2D g2=(Graphics2D)g;
		if(loadedImage != null)
			g.drawImage(loadedImage, 0, 0, null);

		for(ArrayList<Point> line: lines)
		{
			try
			{
			for(int i = 0; i < line.size()-1;i++)
			{
				Point p1 = line.get(i);
				Point p2 = line.get(i+1);
				g.setColor(p1.getC());
				g2.setStroke(new BasicStroke(p1.getPW()));
				g.drawLine(p1.getx(), p1.gety(), p2.getx(), p2.gety());
			}
			}
			catch(Exception e){}
		}
		for(Shape s:shapes)
		{
			g.setColor(s.getC());
			g2.setStroke(new BasicStroke(s.getPW()));
			if(s instanceof Block)
			{
				g2.draw(((Block)s).getRect());
			}
		}
		if(freeLineOn)
		{
			for(int i = 0; i < points.size()-1;i++)
			{
				Point p1 = points.get(i);
				Point p2 = points.get(i+1);
				g.setColor(p1.getC());
				g2.setStroke(new BasicStroke(p1.getPW()));
				g.drawLine(p1.getx(), p1.gety(), p2.getx(), p2.gety());
			}
		}
		/*if(rectangleOn)
		{
			if(currentShape!=null)
			{
			g.setColor(currentColor);
			g2.setStroke(new BasicStroke(currentShape.getPW()));
			g2.draw(((Block)currentShape).getRect());
			//System.out.println(currentShape.toString());
			}
		}*/

	}

	public void stateChanged(ChangeEvent e)
	{
		currentColor = colorChooser.getColor();
	}

	public BufferedImage createImage()
	{
		int width = this.getWidth();
		int height = this.getHeight();
		BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
		Graphics2D g2 = img.createGraphics();
		this.paint(g2);
		g2.dispose();
		return img;
	}

	public void mouseExited(MouseEvent e)
	{
	}
	public void mouseEntered(MouseEvent e)
	{
	}
	public void mouseReleased(MouseEvent e)
	{
		if(freeLineOn)
		{
			lines.add(points);
			points =new ArrayList<Point>();
			commandOrder.push("freeLine");
		}
		if(rectangleOn)
		{
			first = true;

			commandOrder.push("shape");
		}

		repaint();
	}
	public void mousePressed(MouseEvent e)
	{
	}
	public void mouseClicked(MouseEvent e)
	{
	}
	public void mouseMoved(MouseEvent e)
	{
	}

	public void mouseDragged(MouseEvent e)
	{
		if(freeLineOn)
			points.add(new Point(e.getX(), e.getY(), currentColor, stylusSize));
		if(rectangleOn)
		{
			if(first)
			{
				currX=e.getX();
				currY = e.getY();
				//System.out.println(currY);
				currentShape = new Block(currX, currY, 100, 100, currentColor, (int)sizeB.getValue());
				//System.out.println(currentShape.gety());
				first=false;
				shapes.add(currentShape);
			}
			else
			{
				currWidth=Math.abs(e.getX()-currX);
				currHeight=Math.abs(e.getY()-currY);
				if(e.getX()-currX < 0)
					currentShape.setX(e.getX());
				if(e.getY()-currY < 0)
					currentShape.setY(e.getY());
				currentShape.setWidth(currWidth);
				currentShape.setHeight(currHeight);
			}
		}

		repaint();
	}


	public void actionPerformed(ActionEvent e)
	{
		for(int i = 0; i < colorOptions.length; i++)
		{
			if(e.getSource() == colorOptions[i])
			{
				System.out.println("ACTION");
				currentColor = colors[i];
			}
		}
		if(e.getSource() == freeLineOption)
		{
			freeLineOn = true;
			rectangleOn = false;
			freeLineOption.setBackground(Color.LIGHT_GRAY);
			rectOption.setBackground(null);
		}
		if(e.getSource() == rectOption)
		{
			freeLineOn = false;
			rectangleOn = true;
			rectOption.setBackground(Color.LIGHT_GRAY);
			freeLineOption.setBackground(null);
		}
		if(e.getSource() == undo)
		{
			if(commandOrder.size() > 0)
			{
				String lastCommand = commandOrder.pop();
				undoCommandOrder.push(lastCommand);
				if(lastCommand.equals("freeLine"))
				{
					if(lines.size()>0)
					{
						undoLines.push(lines.remove(lines.size()-1));
						repaint();
					}

				}
				if(lastCommand.equals("shape"))
				{
					if(shapes.size()>0)
					{
						undoShapes.push(shapes.remove(shapes.size()-1));
						repaint();
					}
				}
			}
		}
		if(e.getSource() == redo)
		{
			String lastRemovedCommand = undoCommandOrder.pop();
			commandOrder.push(lastRemovedCommand);
			if(lastRemovedCommand.equals("freeLine"))
			{
				if(undoLines.size()>0)
				{
					lines.add(undoLines.pop());
					repaint();
				}
			}
			if(lastRemovedCommand.equals("shape"))
			{
				if(undoShapes.size()>0)
				{
					shapes.add(undoShapes.pop());
					repaint();
				}
			}
		}
		if(e.getSource() == save)
		{
			FileFilter filter = new FileNameExtensionFilter("*.png", "png");
			fileChooser.setFileFilter(filter);
			if(fileChooser.showSaveDialog(null) == JFileChooser.APPROVE_OPTION)
			{
				File file = fileChooser.getSelectedFile();
				try
				{
					ImageIO.write(createImage(), "png", new File(file.getAbsolutePath()+".png"));
				}catch(IOException exc){}
			}
		}
		if(e.getSource() == open)
		{
			fileChooser.showOpenDialog(null);
			File imgFile = fileChooser.getSelectedFile();
			try
			{
				loadedImage = ImageIO.read(imgFile);
			}catch(IOException exc){}
			shapes = new ArrayList<>();
			points=new ArrayList<Point>();
			lines = new ArrayList<ArrayList<Point>>();
			undoLines = new Stack<ArrayList<Point>>();
			undoShapes = new Stack<Shape>();
			commandOrder = new Stack<String>();
			undoCommandOrder = new Stack<String>();
			repaint();
		}
	}

	public void adjustmentValueChanged(AdjustmentEvent e)
	{
		if(e.getSource() == sizeB)
		{
			stylusSize = sizeB.getValue();
			System.out.println(stylusSize);
		}

	}

	public static void main(String[]args)
	{
		PaintProgram app=new PaintProgram();
	}

	public class Point
	{
		private int x,y, penWidth;
		private Color color;
		public Point(int x, int y, Color c, int pw)
		{
			  this.x=x;
			  this.y=y;
			  color = c;
			  penWidth = pw;
		}
		public int getx(){return x;}
		public int gety(){return y;}
		public int getPW(){return penWidth;}
		public Color getC(){return color;}
	}

	public class Shape
	{
		private int x;
		private int y;
		private int width, height;
		private Color color;
		private int penWidth;
		public Shape(int x, int y, int width, int height, Color color, int penWidth)
		{
			this.x=x;
			this.y=y;
			this.color = color;
			this.penWidth = penWidth;
			this.width = width;
			this.height = height;
		}
		public int getx(){return x;}
		public int gety(){return y;}
		public int getPW(){return penWidth;}
		public Color getC(){return color;}
		public int getWidth(){return width;}
		public int getHeight(){return height;}
		public void setWidth(int width){this.width = width;}
		public void setHeight(int height){this.height=height;}
		public void setX(int a){x=a;}
		public void setY(int a){y=a;}
		public String toString()
		{
			return x+", "+y+", w:"+width+", h:"+height;
		}
	}

	public class Block extends Shape
	{
		public Block(int x, int y, int width, int height, Color color, int penWidth)
		{
			super(x, y, width, height, color, penWidth);
		}
		public Rectangle getRect()
		{
			return new Rectangle(getx(), gety(), getWidth(), getHeight());
		}
	}
}