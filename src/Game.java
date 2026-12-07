import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;
import javax.imageio.ImageIO;
import javax.swing.*;

public class Game extends JPanel  implements Runnable, KeyListener, MouseWheelListener, MouseListener, MouseMotionListener{


	private BufferedImage back;

	private static final int charSelectScreen = 0;
	private static final int spellbookScreen = 1;
	private static final int exploreScreen = 2;

	private int currentScreen = charSelectScreen;

	//ai written code to pull images from the sprite_grid
	private BufferedImage spriteSheet;
	private static final int frameSize = 64;
	private static final int characterFrameSize = 128;
	private static final int framesPerCharacter = 18;
	private static final int spriteMargin = 4;
	private static final int spritePadding = 4;

	//the columns of the sprite grid
	private static final int dirFront = 0;
	private static final int dirRight = 1;
	private static final int dirLeft = 2;
	private static final int dirJumpFront = 3;
	private static final int dirJumpRight = 4;
	private static final int dirJumpLeft = 5;
	private static final int dirFallFront = 6;
	private static final int dirFallRight = 7;
	private static final int dirFallLeft = 8;
	private BufferedImage[][] frames;

	private Character[] roster = new Character[] {
		new Mossback(),
		new Croakfang(),
		new Glimmerswarm(),
		new Cindertail()
	};

	private int selectedIndex = 0;

	//spin animation
	private static final int spinTime = 50;
	private static final int frontPauseTime = 200;
	private int spinCounter = 0;
	private int spinDirection = dirFront;
	private static final int spinStepTime = 40;
	private int spinStepCounter = 0;
	private int spinStep = 0;

	//ai written code to pull images from the 4 spell grids
	//aim directions match the order of the spell grids: down, up, left, right
	private static final int aimDown = 0;
	private static final int aimUp = 1;
	private static final int aimLeft = 2;
	private static final int aimRight = 3;
	private BufferedImage[][][] spellFrames;

	private SpellBook book = new SpellBook();


	private BufferedImage[][] runeFrames;
	private int runeFrame = 0;
	private int runeFrameTimer = 0;

	private int spellFrame = 0;
	private int spellFrameTimer = 0;

	private int spellbookScroll = 0;
	private int spellbookMaxScroll = 0;
	private boolean upHeld = false;
	private boolean downHeld = false;

	private static final int viewHeight = 288;
	private static final int imageScale = 2;
	private static final int hitWidth = 17;
	private static final int hitHeight = 40;
	private static final double jumpSpeed = 2.5;
	private static final double gravity = 0.035;
	private static final double maxFallSpeed = 3.0;
	private int animStep = 0;
	private int animTimer = 0;

	private Level level;
	private double cameraX = 0;
	private double cameraY = 0;
	private Room currentRoom;
	private BiomeExit exitTaken;
	private static final int fadeTime = 60;
	private static final int titleTime = 600;
	private int fadeTimer = 0;
	private int fadeOutTimer = 0;
	private int titleTimer = 0;
	private int explorerRow = 0;
	private double walkSpeed = 1.0;
	private double playerX = 0;
	private double playerY = 0;
	private double velocityY = 0;
	private boolean onGround = false;
	private int facing = dirFront;
	private double moveAmount = 0;
	private boolean leftHeld = false;
	private boolean rightHeld = false;
	private boolean jumpHeld = false;
	private boolean jumpQueued = false;
	private boolean dropHeld = false;
	private int downTapTimer = 0;
	private int dropTimer = 0;

	private static final int spellTile = 40;
	private static final int spellPicture = 64;
	private static final int worldRuneSize = 24;
	private static final int maxChain = 3;
	private Character hero;
	private ArrayList<Rune> chain = new ArrayList<Rune>();
	private ArrayList<SpellEffect> effects = new ArrayList<SpellEffect>();
	private RuneCircle circle = new RuneCircle();
	private boolean faceRight = true;
	private int manaTimer = 0;
	private boolean showEndMessage = false;

	private static final int enemyCount = 12;
	private static final int enemyColumns = 25;
	private static final int enemyStillColumn = 0;
	private static final int enemyRightColumn = 1;
	private static final int enemyLeftColumn = 9;
	private static final int enemyFadeTime = 80;
	private static final int enemyAttackTime = 100;
	private static final int enemyHitTime = 55;
	private static final int enemyRecoverTime = 25;
	private static final int enemyCooldownTime = 300;
	private static final int enemyAttackColumn = 4;
	private static final int enemyUpRightColumn = 17;
	private static final int enemyUpLeftColumn = 20;
	private static final int enemyRecoverRightColumn = 23;
	private static final int enemyRecoverLeftColumn = 24;
	private static final int enemyHitWidth = 30;
	private static final int enemyHitHeight = 40;
	private BufferedImage[][] enemyFrames;
	private String[] enemyNames = new String[] {
		"Bog Leech", "Swamp Lurker", "Mire Wraith",
		"Cinder Gnat", "Magma Toad", "Charred Stalker",
		"Glowcap Crawler", "Drowned Angler", "Bonewater Crab",
		"Thorn Beetle", "Vine Snapper", "Dusk Moth"
	};
	private ArrayList<Enemy> enemies = new ArrayList<Enemy>();
	private static final double enemyWalkSpeed = 0.75;
	private static final double enemyFlySpeed = 0.6;
	private static final int enemyNoticeRange = 260;
	private static final int enemyStopDistance = 28;
	private static final int maxEnemies = 4;
	private int spawnTimer = 0;
	private Rectangle[][] spellArea;
	private int respawnX = 0;
	private int respawnY = 0;

	private ArrayList<Level> levels = new ArrayList<Level>();

	private File saveFile = new File("save.txt");
	private boolean hasSave = false;
	private int savedCharacter = 0;
	private String savedLevel = "";
	private int savedX = 0;
	private int savedY = 0;
	private int savedHp = 0;
	private int enemiesBeaten = 0;
	private int[] savedEnemiesLeft = new int[4];
	private ArrayList<String> savedRunes = new ArrayList<String>();


	public Game() {

		loadSprites();
		loadSpellSprites();
		loadRuneSprites();
		loadEnemySprites();

		levels.add(new Swamp());
		levels.add(new EmberMarsh());
		levels.add(new SunkenCaverns());
		levels.add(new Canopy());

		this.addKeyListener(this);
		this.addMouseListener(this);
		this.addMouseMotionListener(this);
		this.addMouseWheelListener(this);
		new Thread(this).start();

	}

	private void loadSprites() {
		try {
			spriteSheet = ImageIO.read(new File("spriteGrid.png"));
		} catch (IOException e) {
			System.out.println("Could not load spriteGrid.png: " + e);
			spriteSheet = null;
		}

		frames = new BufferedImage[roster.length][framesPerCharacter];
		if (spriteSheet == null) {
			return;
		}

		for (int row = 0; row < roster.length; row++) {
			for (int col = 0; col < framesPerCharacter; col++) {
				int sx = spriteMargin + col * (characterFrameSize + spritePadding);
				int sy = spriteMargin + row * (characterFrameSize + spritePadding);
				frames[row][col] = spriteSheet.getSubimage(sx, sy, characterFrameSize, characterFrameSize);
			}
		}
	}

	private void loadSpellSprites() {
		spellFrames = new BufferedImage[4][book.getSpellCount()][3];
		spellArea = new Rectangle[4][book.getSpellCount()];
		loadSpellGrid(aimDown, "spellGridDown.png");
		loadSpellGrid(aimUp, "spellGridUp.png");
		loadSpellGrid(aimLeft, "spellGridLeft.png");
		loadSpellGrid(aimRight, "spellGridRight.png");
	}

	private void loadSpellGrid(int direction, String fileName) {
		BufferedImage sheet;
		try {
			sheet = ImageIO.read(new File(fileName));
		} catch (IOException e) {
			System.out.println("Could not load " + fileName + ": " + e);
			return;
		}

		for (int row = 0; row < book.getSpellCount(); row++) {
			for (int col = 0; col < 3; col++) {
				int sx = spriteMargin + col * (frameSize + spritePadding);
				int sy = spriteMargin + row * (frameSize + spritePadding);
				spellFrames[direction][row][col] = sheet.getSubimage(sx, sy, frameSize, frameSize);
			}
			spellArea[direction][row] = findArt(spellFrames[direction][row][1]);
		}
	}

	private Rectangle findArt(BufferedImage picture) {
		int left = frameSize;
		int right = -1;
		int top = frameSize;
		int bottom = -1;
		for (int y = 0; y < frameSize; y++) {
			for (int x = 0; x < frameSize; x++) {
				Color c = new Color(picture.getRGB(x, y), true);
				if (c.getAlpha() > 100) {
					if (x < left) {
						left = x;
					}
					if (x > right) {
						right = x;
					}
					if (y < top) {
						top = y;
					}
					if (y > bottom) {
						bottom = y;
					}
				}
			}
		}
		return new Rectangle(left, top, right - left + 1, bottom - top + 1);
	}

	private void loadRuneSprites() {
		runeFrames = new BufferedImage[12][4];
		BufferedImage sheet;
		try {
			sheet = ImageIO.read(new File("runeGrid.png"));
		} catch (IOException e) {
			System.out.println("Could not load runeGrid.png: " + e);
			return;
		}

		for (int row = 0; row < 12; row++) {
			for (int col = 0; col < 4; col++) {
				int sx = spriteMargin + col * (frameSize + spritePadding);
				int sy = spriteMargin + row * (frameSize + spritePadding);
				runeFrames[row][col] = sheet.getSubimage(sx, sy, frameSize, frameSize);
			}
		}
	}

	//ai written code to pull images from the enemy grid
	private void loadEnemySprites() {
		enemyFrames = new BufferedImage[enemyCount][enemyColumns];
		BufferedImage sheet;
		try {
			sheet = ImageIO.read(new File("enemyGrid.png"));
		} catch (IOException e) {
			System.out.println("Could not load enemyGrid.png: " + e);
			return;
		}

		for (int row = 0; row < enemyCount; row++) {
			for (int col = 0; col < enemyColumns; col++) {
				int sx = spriteMargin + col * (characterFrameSize + spritePadding);
				int sy = spriteMargin + row * (characterFrameSize + spritePadding);
				enemyFrames[row][col] = sheet.getSubimage(sx, sy, characterFrameSize, characterFrameSize);
			}
		}
	}

	  public void run()
	   {
	   	try
	   	{
	   		repaint();
	   		while(true)
	   		{
	   		   Thread.currentThread().sleep(5);
	   		   updateSpin();
	   		   if (currentScreen == spellbookScreen) {
	   			   updateSpellbook();
	   		   }
	   		   if (currentScreen == exploreScreen) {
	   			   updateExploring();
	   		   }
	            repaint();
	         }
	      }catch(Exception e)
	      {
	      }
	  	}


	  public  void paint(Graphics g){

		  Graphics2D  twoDgraph= (Graphics2D)g;

		if(back==null)
		   back = (BufferedImage)(createImage(getWidth(),getHeight()));


		Graphics g2d = back.createGraphics();


		g2d.clearRect(0,0,getSize().width, getSize().height);

		switch (currentScreen) {
			case charSelectScreen:
				drawCharacterSelect((Graphics2D) g2d);
				break;
			case spellbookScreen:
				drawSpellbook((Graphics2D) g2d);
				break;
			case exploreScreen:
				drawExploring((Graphics2D) g2d);
				break;
		}




		twoDgraph.drawImage(back, null, 0, 0);





	}

	private void drawCharacterSelect(Graphics2D g2d) {
		int w = getWidth();
		int h = getHeight();

		g2d.setColor(new Color(238, 233, 214));
		g2d.fillRect(0, 0, w, h);

		g2d.setColor(new Color(30, 22, 15));
		g2d.setFont(new Font("Arial", Font.BOLD, h / 20));
		drawCentered(g2d, "SELECT YOUR CHARACTER", w / 2, h / 8);

		int statBoxWidth = w / 4;
		int statBoxMargin = w / 32;
		int statBoxHeight = getStatLineHeight() * 11;

		int characterAreaWidth = w - statBoxWidth - statBoxMargin * 2;
		int slotSpacing = characterAreaWidth / (roster.length + 1);
		int centerY = h / 2;

		int maxSpriteSize = h / 3;
		int spriteSize = Math.min(maxSpriteSize, (int) (slotSpacing * 0.85));

		//keeps the pixel art sharp instead of blurry when it gets scaled up
		g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

		for (int i = 0; i < roster.length; i++) {
			boolean isSelected = (i == selectedIndex);

			int drawSize = spriteSize * 3 / 4;
			int nameSize = h / 45;
			int dir = dirFront;

			if (isSelected) {
				drawSize = spriteSize;
				nameSize = h / 33;
				dir = spinDirection;
			}

			int slotX = slotSpacing * (i + 1);
			int drawX = slotX - drawSize / 2;
			int drawY = centerY - drawSize / 2;

			if (isSelected) {
				g2d.setColor(new Color(222, 214, 188));
				g2d.fillRect(drawX, drawY, drawSize, drawSize);
			}

			int step = 0;
			if (isSelected) {
				step = spinStep;
			}
			int bigSize = drawSize * 4 / 3;
			g2d.drawImage(frames[i][dir * 2 + step], slotX - bigSize / 2, drawY + drawSize - bigSize, bigSize, bigSize, null);

			g2d.setColor(new Color(30, 22, 15));
			g2d.setFont(new Font("Arial", Font.BOLD, nameSize));
			drawCentered(g2d, roster[i].getName(), slotX, drawY + drawSize + h / 12);
		}

		drawStatBox(g2d, roster[selectedIndex], w - statBoxWidth - statBoxMargin, centerY - statBoxHeight / 2, statBoxWidth, statBoxHeight);

		g2d.setColor(new Color(90, 80, 65));
		g2d.setFont(new Font("Arial", Font.PLAIN, h / 45));
		drawCentered(g2d, "Use ARROW KEYS or WASD to choose", w / 2, h - h / 12);
		drawCentered(g2d, "Press B to open the spellbook          Press ENTER to explore", w / 2, h - h / 30);
	}

	//one line of text in the stat box, used for the box height too
	private int getStatLineHeight() {
		return getHeight() / 26;
	}

	private void updateSpin() {
		spinCounter++;

		spinStepCounter++;
		if (spinStepCounter >= spinStepTime) {
			spinStepCounter = 0;
			if (spinStep == 0) {
				spinStep = 1;
			} else {
				spinStep = 0;
			}
		}

		//idle, right, left, jump, fall, then a pause on idle before it starts over
		if (spinCounter < spinTime) {
			spinDirection = dirFront;
		} else if (spinCounter < spinTime * 2) {
			spinDirection = dirRight;
		} else if (spinCounter < spinTime * 3) {
			spinDirection = dirLeft;
		} else if (spinCounter < spinTime * 4) {
			spinDirection = dirJumpFront;
		} else if (spinCounter < spinTime * 5) {
			spinDirection = dirFallFront;
		} else if (spinCounter < spinTime * 5 + frontPauseTime) {
			spinDirection = dirFront;
		} else {
			spinCounter = 0;
		}
	}

	private void drawStatBox(Graphics2D g2d, Character c, int x, int y, int boxWidth, int boxHeight) {
		int lineHeight = getStatLineHeight();
		int corner = lineHeight / 2;

		g2d.setColor(new Color(250, 246, 235));
		g2d.fillRoundRect(x, y, boxWidth, boxHeight, corner, corner);
		g2d.setColor(Color.BLACK);
		g2d.setStroke(new BasicStroke(getHeight() / 250 + 1));
		g2d.drawRoundRect(x, y, boxWidth, boxHeight, corner, corner);

		int textX = x + lineHeight;
		int textY = y + lineHeight + lineHeight / 2;

		g2d.setFont(new Font("Arial", Font.BOLD, lineHeight * 3 / 4));
		g2d.setColor(new Color(30, 22, 15));
		g2d.drawString(c.getName(), textX, textY);
		textY += lineHeight + lineHeight / 4;

		g2d.setFont(new Font("Arial", Font.PLAIN, lineHeight * 3 / 5));
		g2d.setColor(new Color(90, 80, 65));

		g2d.drawString("HP: " + c.getHp(), textX, textY);
		textY += lineHeight;
		g2d.drawString("Stamina: " + c.getStamina(), textX, textY);
		textY += lineHeight;
		g2d.drawString("Mana: " + c.getMana(), textX, textY);
		textY += lineHeight;
		g2d.drawString("Speed: " + c.getSpeed(), textX, textY);
		textY += lineHeight;
		g2d.drawString("Defense: " + c.getDefense(), textX, textY);
		textY += lineHeight;

		textY += lineHeight / 4;
		g2d.setColor(new Color(30, 22, 15));
		g2d.setFont(new Font("Arial", Font.BOLD, lineHeight * 3 / 5));
		g2d.drawString("Element: " + c.getElement(), textX, textY);
		textY += lineHeight;
		g2d.drawString("Special Rune: " + c.getSpecialRune().getName(), textX, textY);
	}

	private void drawCentered(Graphics2D g2d, String text, int centerX, int y) {
		FontMetrics fm = g2d.getFontMetrics();
		int textWidth = fm.stringWidth(text);
		g2d.drawString(text, centerX - textWidth / 2, y);
	}

	private void openSpellbook() {
		currentScreen = spellbookScreen;
		spellbookScroll = 0;
		upHeld = false;
		downHeld = false;
	}

	private void updateSpellbook() {
		int scrollSpeed = getHeight() / 300 + 1;
		if (upHeld) {
			spellbookScroll = spellbookScroll - scrollSpeed;
		}
		if (downHeld) {
			spellbookScroll = spellbookScroll + scrollSpeed;
		}
		if (spellbookScroll > spellbookMaxScroll) {
			spellbookScroll = spellbookMaxScroll;
		}
		if (spellbookScroll < 0) {
			spellbookScroll = 0;
		}

		runeFrameTimer++;
		if (runeFrameTimer >= 25) {
			runeFrameTimer = 0;
			runeFrame++;
			if (runeFrame >= 4) {
				runeFrame = 0;
			}
		}

		spellFrameTimer++;
		if (spellFrameTimer >= 40) {
			spellFrameTimer = 0;
			spellFrame++;
			if (spellFrame >= 3) {
				spellFrame = 0;
			}
		}
	}

	private void drawSpellbook(Graphics2D g2d) {
		int w = getWidth();
		int h = getHeight();

		g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

		g2d.setColor(new Color(238, 233, 214));
		g2d.fillRect(0, 0, w, h);

		int margin = w / 32;
		int gap = h / 50;
		int cardWidth = (w - margin * 2 - gap) / 2;
		int rightX = margin + cardWidth + gap;
		int runeCardHeight = h / 8;
		int spellCardHeight = h / 6;
		int headerHeight = h / 12;
		int titleHeight = h / 7;
		int footerHeight = h / 14;

		int scroll = spellbookScroll;
		int y = titleHeight + gap - scroll;

		drawSectionHeader(g2d, "RUNES  (" + book.getRuneCount() + ")", margin, y + headerHeight * 2 / 3);
		y = y + headerHeight;

		for (int i = 0; i < book.getRuneCount(); i = i + 2) {
			drawRuneCard(g2d, book.getRune(i), margin, y, cardWidth, runeCardHeight);
			if (i + 1 < book.getRuneCount()) {
				drawRuneCard(g2d, book.getRune(i + 1), rightX, y, cardWidth, runeCardHeight);
			}
			y = y + runeCardHeight + gap;
		}

		y = y + gap;
		drawSectionHeader(g2d, "SPELLS  (" + book.getSpellCount() + ")", margin, y + headerHeight * 2 / 3);
		y = y + headerHeight;

		for (int i = 0; i < book.getSpellCount(); i = i + 2) {
			drawSpellCard(g2d, book.getSpell(i), i, margin, y, cardWidth, spellCardHeight);
			if (i + 1 < book.getSpellCount()) {
				drawSpellCard(g2d, book.getSpell(i + 1), i + 1, rightX, y, cardWidth, spellCardHeight);
			}
			y = y + spellCardHeight + gap;
		}

		spellbookMaxScroll = y + scroll - (h - footerHeight);

		g2d.setColor(new Color(238, 233, 214));
		g2d.fillRect(0, 0, w, titleHeight);
		g2d.fillRect(0, h - footerHeight, w, footerHeight);

		g2d.setColor(new Color(30, 22, 15));
		g2d.fillRect(margin, titleHeight - 3, w - margin * 2, 3);
		g2d.fillRect(margin, h - footerHeight, w - margin * 2, 3);
		g2d.setFont(new Font("Arial", Font.BOLD, h / 20));
		drawCentered(g2d, "SPELLBOOK", w / 2, h / 11);

		g2d.setColor(new Color(90, 80, 65));
		g2d.setFont(new Font("Arial", Font.PLAIN, h / 45));
		drawCentered(g2d, "SCROLL WHEEL, W / S or UP / DOWN to scroll          B to go back", w / 2, h - h / 45);
	}

	private void drawSectionHeader(Graphics2D g2d, String text, int x, int y) {
		g2d.setColor(new Color(30, 22, 15));
		g2d.setFont(new Font("Arial", Font.BOLD, getHeight() / 28));
		g2d.drawString(text, x, y);
	}

	private int drawCard(Graphics2D g2d, int x, int y, int cardWidth, int cardHeight) {
		int h = getHeight();
		int corner = h / 50;
		int pad = cardHeight / 10;
		int pictureSize = cardHeight - pad * 2;

		g2d.setColor(new Color(250, 246, 235));
		g2d.fillRoundRect(x, y, cardWidth, cardHeight, corner, corner);
		g2d.setColor(Color.BLACK);
		g2d.setStroke(new BasicStroke(h / 400 + 1));
		g2d.drawRoundRect(x, y, cardWidth, cardHeight, corner, corner);

		g2d.setColor(new Color(28, 38, 40));
		g2d.fillRoundRect(x + pad, y + pad, pictureSize, pictureSize, corner, corner);
		return pictureSize;
	}

	private void drawRuneCard(Graphics2D g2d, Rune r, int x, int y, int cardWidth, int cardHeight) {
		int h = getHeight();
		int pad = cardHeight / 10;
		int pictureSize = drawCard(g2d, x, y, cardWidth, cardHeight);

		g2d.drawImage(runeFrames[r.getSpriteRow()][runeFrame], x + pad, y + pad, pictureSize, pictureSize, null);

		int textX = x + pad * 2 + pictureSize;
		int lineHeight = cardHeight / 4;
		int textY = y + pad + lineHeight * 3 / 4;

		g2d.setColor(new Color(30, 22, 15));
		g2d.setFont(new Font("Arial", Font.BOLD, h / 38));
		g2d.drawString(r.getName(), textX, textY);
		textY = textY + lineHeight;

		g2d.setColor(new Color(90, 80, 65));
		g2d.setFont(new Font("Arial", Font.PLAIN, h / 52));
		g2d.drawString("Element: " + r.getElement() + "     Used in " + book.countSpellsWith(r.getName()) + " spells", textX, textY);
		textY = textY + lineHeight;
		g2d.drawString(getRuneSource(r), textX, textY);
	}

	private String getRuneSource(Rune r) {
		if (r.getSpriteRow() <= 3) {
			return "Every character starts with this rune";
		}

		for (int i = 0; i < roster.length; i++) {
			if (roster[i].getSpecialRune().getName().equals(r.getName())) {
				return roster[i].getName() + "'s special rune";
			}
		}

		return "Found out in the swamp";
	}

	private void drawSpellCard(Graphics2D g2d, Spell spell, int row, int x, int y, int cardWidth, int cardHeight) {
		int h = getHeight();
		int pad = cardHeight / 10;
		int pictureSize = drawCard(g2d, x, y, cardWidth, cardHeight);

		BufferedImage spellPicture = spellFrames[aimRight][row][spellFrame];
		if (spellPicture != null) {
			g2d.drawImage(spellPicture, x + pad, y + pad, pictureSize, pictureSize, null);
		}

		int textX = x + pad * 2 + pictureSize;
		int lineHeight = cardHeight / 5;
		int textY = y + pad + lineHeight * 3 / 4;

		g2d.setColor(new Color(30, 22, 15));
		g2d.setFont(new Font("Arial", Font.BOLD, h / 38));
		g2d.drawString(spell.getName(), textX, textY);
		textY = textY + lineHeight;

		g2d.setColor(new Color(90, 80, 65));
		g2d.setFont(new Font("Arial", Font.PLAIN, h / 52));
		g2d.drawString(spell.getType() + " spell     " + spell.getElement() + "     Power " + spell.getPower(), textX, textY);
		textY = textY + lineHeight;

		String extra = "";
		if (spell instanceof RangedSpell) {
			RangedSpell ranged = (RangedSpell) spell;
			extra = "Range: " + ranged.getRange() + " tiles";
		} else if (spell instanceof MeleeSpell) {
			MeleeSpell melee = (MeleeSpell) spell;
			extra = "+" + melee.getBonusDamage() + " damage up close";
		} else if (spell instanceof HealingSpell) {
			extra = "Heals you instead of hurting an enemy";
		}
		String[] recipe = spell.getRecipe();
		extra = extra + "     Costs " + book.getManaCost(recipe.length) + " mana";
		g2d.drawString(extra, textX, textY);
		textY = textY + lineHeight / 3;

		int iconSize = lineHeight * 5 / 4;
		int iconX = textX;
		g2d.setFont(new Font("Arial", Font.BOLD, h / 55));
		FontMetrics fm = g2d.getFontMetrics();
		for (int i = 0; i < recipe.length; i++) {
			if (i > 0) {
				g2d.setColor(new Color(30, 22, 15));
				g2d.drawString("+", iconX, textY + iconSize * 2 / 3);
				iconX = iconX + fm.stringWidth("+ ") + 2;
			}

			Rune r = book.findRune(recipe[i]);
			if (r != null) {
				g2d.drawImage(runeFrames[r.getSpriteRow()][1], iconX, textY, iconSize, iconSize, null);
			}
			iconX = iconX + iconSize;

			g2d.setColor(new Color(30, 22, 15));
			g2d.drawString(recipe[i], iconX, textY + iconSize * 2 / 3);
			iconX = iconX + fm.stringWidth(recipe[i] + " ") + 4;
		}
	}



	private double getZoom() {
		return getHeight() / (double) viewHeight;
	}

	private double getViewWidth() {
		return getWidth() / getZoom();
	}

	private void startExploring() {
		if (hero != null) {
			saveProgress();
			clearEnemies();
		}
		explorerRow = selectedIndex;
		hero = makeHero(selectedIndex);
		walkSpeed = 0.8 + hero.getSpeed() / 200.0;

		level = levels.get(0);
		Background bg = level.getBackground();
		fadeOutTimer = 0;

		showEndMessage = false;

		if (hasSave) {
			loadSave();
		} else {
			placePlayer(bg.getStartX(), bg.getStartY());
		}

		synchronized (effects) {
			effects.clear();
		}
		chain.clear();
		circle.close();
		faceRight = true;
		manaTimer = 0;
		upHeld = false;

		leftHeld = false;
		rightHeld = false;
		jumpHeld = false;
		jumpQueued = false;
		currentScreen = exploreScreen;
	}

	public void createFile() {
		try {
			if (saveFile.createNewFile()) {
				System.out.println("Save file created successfully");
			} else {
				System.out.println("Save file already exists");
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public void readFile() {
		try {
			Scanner in = new Scanner(saveFile);
			ArrayList<String> lines = new ArrayList<String>();
			while (in.hasNextLine()) {
				lines.add(in.nextLine());
			}
			in.close();

			if (lines.size() < 10) {
				return;
			}
			savedCharacter = Integer.parseInt(lines.get(0));
			savedLevel = lines.get(1);
			savedX = Integer.parseInt(lines.get(2));
			savedY = Integer.parseInt(lines.get(3));
			savedHp = Integer.parseInt(lines.get(4));
			enemiesBeaten = Integer.parseInt(lines.get(5));
			for (int i = 0; i < 4; i++) {
				savedEnemiesLeft[i] = Integer.parseInt(lines.get(6 + i));
			}
			for (int i = 10; i < lines.size(); i++) {
				savedRunes.add(lines.get(i));
			}
			hasSave = true;
			selectedIndex = savedCharacter;
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public void writeToFile() {
		if (hero != null) {
			saveProgress();
		}
		if (!hasSave) {
			return;
		}
		try {
			FileWriter writer = new FileWriter(saveFile);
			writer.write(savedCharacter + "\n");
			writer.write(savedLevel + "\n");
			writer.write(savedX + "\n");
			writer.write(savedY + "\n");
			writer.write(savedHp + "\n");
			writer.write(enemiesBeaten + "\n");
			for (int i = 0; i < 4; i++) {
				writer.write(savedEnemiesLeft[i] + "\n");
			}
			for (int i = 0; i < savedRunes.size(); i++) {
				writer.write(savedRunes.get(i) + "\n");
			}
			writer.close();
			System.out.println("Wrote to the save file");
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private void saveProgress() {
		hasSave = true;
		savedCharacter = explorerRow;
		savedLevel = level.getBackground().getName();
		savedX = (int) (playerX + hitWidth / 2.0);
		savedY = (int) (playerY + hitHeight);
		savedHp = hero.getHp();
		if (!hero.isAlive()) {
			savedX = respawnX;
			savedY = respawnY;
			savedHp = hero.getMaxHp();
		}

		for (int i = 0; i < levels.size(); i++) {
			savedEnemiesLeft[i] = levels.get(i).getEnemies().size();
			if (levels.get(i) == level) {
				for (int j = 0; j < enemies.size(); j++) {
					if (enemies.get(j).isAlive()) {
						savedEnemiesLeft[i]++;
					}
				}
			}
		}

		savedRunes.clear();
		for (int i = 5; i < hero.getRuneRing().size(); i++) {
			savedRunes.add(hero.getRuneRing().get(i).getName());
		}
	}

	private void loadSave() {
		for (int i = 0; i < levels.size(); i++) {
			while (levels.get(i).getEnemies().size() > savedEnemiesLeft[i]) {
				levels.get(i).getEnemies().poll();
			}
			if (levels.get(i).getBackground().getName().equals(savedLevel)) {
				level = levels.get(i);
			}
		}

		for (int i = 0; i < levels.size(); i++) {
			ArrayList<Rune> runes = levels.get(i).getRunes();
			for (int j = 0; j < runes.size(); j++) {
				if (savedRunes.contains(runes.get(j).getName())) {
					hero.addRune(runes.get(j));
				}
			}
		}

		if (savedHp < hero.getMaxHp()) {
			hero.takeDamage(hero.getMaxHp() - savedHp);
		}
		placePlayer(savedX, savedY);
	}

	private void placePlayer(int feetX, int feetY) {
		playerX = feetX - hitWidth / 2.0;
		playerY = feetY - hitHeight;
		velocityY = 0;
		respawnX = feetX;
		respawnY = feetY;
		currentRoom = level.getBackground().findRoom(feetX, feetY - hitHeight / 2.0);
		fadeTimer = fadeTime;
		titleTimer = titleTime;
		moveCamera();
		spawnEnemies();
	}

	private void leaveLevel(String side) {
		exitTaken = level.getBackground().findExit(side);
		if (exitTaken != null) {
			fadeOutTimer = fadeTime;
		}
	}

	private void changeLevel() {
		String oldName = level.getBackground().getName();
		clearEnemies();
		for (int i = 0; i < levels.size(); i++) {
			if (levels.get(i).getBackground().getName().equals(exitTaken.getTarget())) {
				level = levels.get(i);
			}
		}
		BiomeExit arrival = level.getBackground().findExitTo(oldName);
		placePlayer(arrival.getSpawnX(), arrival.getSpawnY());
	}

	private boolean canStandOn(int row, int col) {
		return getTile(row, col) != null && getTile(row - 1, col) == null && getTile(row - 2, col) == null && getTile(row - 3, col) == null;
	}

	private void spawnEnemies() {
		int count = 2 + (int) (Math.random() * 2);
		for (int i = 0; i < count; i++) {
			spawnEnemy();
		}
		spawnTimer = 800 + (int) (Math.random() * 600);
	}

	private void spawnEnemy() {
		if (currentRoom == null || level.getEnemies().isEmpty()) {
			return;
		}

		double centerX = playerX + hitWidth / 2.0;
		double feetY = playerY + hitHeight;
		int firstCol = currentRoom.getX() / 16;
		int lastCol = (currentRoom.getX() + currentRoom.getWidth()) / 16 - 2;
		int firstRow = currentRoom.getY() / 16 + 3;
		int lastRow = (currentRoom.getY() + currentRoom.getHeight()) / 16 - 1;

		ArrayList<Integer> spotRows = new ArrayList<Integer>();
		ArrayList<Integer> spotCols = new ArrayList<Integer>();
		for (int row = firstRow; row <= lastRow; row++) {
			for (int col = firstCol; col <= lastCol; col++) {
				double x = (col + 1) * 16;
				double y = row * 16;
				boolean farAway = Math.abs(x - centerX) > 140 || Math.abs(y - feetY) > 100;
				for (int i = 0; i < enemies.size(); i++) {
					if (Math.abs(enemies.get(i).getX() - x) < 64 && Math.abs(enemies.get(i).getY() - y) < 48) {
						farAway = false;
					}
				}
				if (canStandOn(row, col) && canStandOn(row, col + 1) && farAway) {
					spotRows.add(row);
					spotCols.add(col);
				}
			}
		}
		if (spotRows.size() == 0) {
			return;
		}

		int pick = (int) (Math.random() * spotRows.size());
		Enemy e = level.getEnemies().poll();
		e.revive();
		e.setPosition((spotCols.get(pick) + 1) * 16, spotRows.get(pick) * 16);
		e.setCooldown(enemyCooldownTime / 2);
		for (int i = 0; i < enemyNames.length; i++) {
			if (enemyNames[i].equals(e.getName())) {
				e.setType(i);
			}
		}
		synchronized (enemies) {
			enemies.add(e);
		}
	}

	private void clearEnemies() {
		synchronized (enemies) {
			for (int i = 0; i < enemies.size(); i++) {
				if (enemies.get(i).isAlive()) {
					level.getEnemies().add(enemies.get(i));
				}
			}
			enemies.clear();
		}
	}

	private void respawn() {
		hero.heal(hero.getMaxHp());
		hero.restoreMana(hero.getMaxMana());
		clearEnemies();
		synchronized (effects) {
			effects.clear();
		}
		placePlayer(respawnX, respawnY);
	}

	private void updateExploring() {
		if (showEndMessage) {
			return;
		}
		if (fadeOutTimer > 0) {
			fadeOutTimer--;
			if (fadeOutTimer == 0 && !hero.isAlive()) {
				respawn();
			} else if (fadeOutTimer == 0) {
				changeLevel();
			}
			return;
		}
		if (fadeTimer > 0) {
			fadeTimer--;
		}
		if (titleTimer > 0) {
			titleTimer--;
		}

		circle.update();
		updateEffects();

		updateEnemies();
		spawnTimer--;
		if (spawnTimer <= 0) {
			spawnTimer = 800 + (int) (Math.random() * 600);
			if (enemies.size() < maxEnemies) {
				spawnEnemy();
			}
		}
		if (!hero.isAlive()) {
			fadeOutTimer = fadeTime;
			return;
		}

		manaTimer++;
		if (manaTimer >= 40) {
			manaTimer = 0;
			hero.restoreMana(1);
		}

		runeFrameTimer++;
		if (runeFrameTimer >= 25) {
			runeFrameTimer = 0;
			runeFrame++;
			if (runeFrame >= 4) {
				runeFrame = 0;
			}
		}

		if (downTapTimer > 0) {
			downTapTimer--;
		}
		if (dropTimer > 0) {
			dropTimer--;
			if (dropHeld) {
				dropTimer = 20;
			}
		}

		moveAmount = 0;
		if (leftHeld) {
			moveAmount = moveAmount - walkSpeed;
			facing = dirLeft;
			faceRight = false;
		}
		if (rightHeld) {
			moveAmount = moveAmount + walkSpeed;
			facing = dirRight;
			faceRight = true;
		}
		if (!leftHeld && !rightHeld) {
			facing = dirFront;
		}

		if (jumpQueued && onGround) {
			velocityY = -jumpSpeed;
		}
		jumpQueued = false;
		if (!jumpHeld && velocityY < -1.0) {
			velocityY = -1.0;
		}

		velocityY = velocityY + level.getBackground().getGravity();
		if (velocityY > maxFallSpeed) {
			velocityY = maxFallSpeed;
		}

		moveSideways(moveAmount);
		onGround = false;
		moveUpOrDown(velocityY);

		int animSpeed = 90;
		if (!onGround && velocityY < 0) {
			animSpeed = 16;
		} else if (!onGround) {
			animSpeed = 50;
		} else if (moveAmount != 0) {
			animSpeed = 24;
		}
		animTimer++;
		if (animTimer >= animSpeed) {
			animTimer = 0;
			if (animStep == 0) {
				animStep = 1;
			} else {
				animStep = 0;
			}
		}

		Background bg = level.getBackground();
		double centerX = playerX + hitWidth / 2.0;
		double centerY = playerY + hitHeight / 2.0;
		if (centerX < 0) {
			leaveLevel("left");
		} else if (centerX > bg.getWidthInPixels()) {
			leaveLevel("right");
		} else if (centerY < 0) {
			leaveLevel("top");
		} else if (centerY > bg.getHeightInPixels()) {
			leaveLevel("bottom");
		}

		Room room = bg.findRoom(centerX, centerY);
		if (room != null && room != currentRoom) {
			currentRoom = room;
			fadeTimer = fadeTime;
			clearEnemies();
			spawnEnemies();
		}

		moveCamera();
		level.getBackground().update(cameraX, cameraY, getViewWidth(), viewHeight);
	}

	private Platform getTile(int row, int col) {
		Platform[][] plats = level.getPlatforms();
		if (row < 0 || col < 0 || row >= plats.length || col >= plats[0].length) {
			return null;
		}
		return plats[row][col];
	}

	private void moveSideways(double amount) {
		playerX = playerX + amount;
		int top = (int) (playerY / 16);
		int bottom = (int) ((playerY + hitHeight - 1) / 16);

		if (amount > 0) {
			int col = (int) ((playerX + hitWidth - 1) / 16);
			for (int row = top; row <= bottom; row++) {
				Platform p = getTile(row, col);
				if (p != null && p.isSolid()) {
					playerX = col * 16 - hitWidth;
					return;
				}
			}
		} else if (amount < 0) {
			int col = (int) (playerX / 16);
			for (int row = top; row <= bottom; row++) {
				Platform p = getTile(row, col);
				if (p != null && p.isSolid()) {
					playerX = (col + 1) * 16;
					return;
				}
			}
		}
	}

	private void moveUpOrDown(double amount) {
		double oldBottom = playerY + hitHeight;
		playerY = playerY + amount;
		int left = (int) (playerX / 16);
		int right = (int) ((playerX + hitWidth - 1) / 16);

		if (amount > 0) {
			int row = (int) ((playerY + hitHeight) / 16);
			for (int col = left; col <= right; col++) {
				Platform p = getTile(row, col);
				if (p != null && (p.isSolid() || (dropTimer == 0 && oldBottom <= p.getY()))) {
					playerY = p.getY() - hitHeight;
					velocityY = 0;
					onGround = true;
					return;
				}
			}
		} else if (amount < 0) {
			int row = (int) (playerY / 16);
			for (int col = left; col <= right; col++) {
				Platform p = getTile(row, col);
				if (p != null && p.isSolid()) {
					playerY = (row + 1) * 16;
					velocityY = 0;
					return;
				}
			}
		}
	}

	private void moveCamera() {
		double viewWidth = getViewWidth();
		double centerX = playerX + hitWidth / 2.0;
		double centerY = playerY + hitHeight / 2.0;

		double boxLeft = cameraX + viewWidth * 0.42;
		double boxRight = cameraX + viewWidth * 0.58;
		double boxTop = cameraY + viewHeight * 0.35;
		double boxBottom = cameraY + viewHeight * 0.62;

		if (centerX > boxRight) {
			cameraX = cameraX + (centerX - boxRight);
		}
		if (centerX < boxLeft) {
			cameraX = cameraX - (boxLeft - centerX);
		}
		if (centerY > boxBottom) {
			cameraY = cameraY + (centerY - boxBottom);
		}
		if (centerY < boxTop) {
			cameraY = cameraY - (boxTop - centerY);
		}

		Background bg = level.getBackground();
		int left = 0;
		int top = 0;
		int right = bg.getWidthInPixels();
		int bottom = bg.getHeightInPixels();
		if (currentRoom != null) {
			left = currentRoom.getX();
			top = currentRoom.getY();
			right = left + currentRoom.getWidth();
			bottom = top + currentRoom.getHeight();
		}

		if (right - left <= viewWidth) {
			cameraX = left + (right - left - viewWidth) / 2;
		} else if (cameraX < left) {
			cameraX = left;
		} else if (cameraX > right - viewWidth) {
			cameraX = right - viewWidth;
		}

		if (bottom - top <= viewHeight) {
			cameraY = top + (bottom - top - viewHeight) / 2;
		} else if (cameraY < top) {
			cameraY = top;
		} else if (cameraY > bottom - viewHeight) {
			cameraY = bottom - viewHeight;
		}
	}

	private void updateEnemies() {
		synchronized (enemies) {
			for (int i = enemies.size() - 1; i >= 0; i--) {
				Enemy e = enemies.get(i);
				if (e.isAlive()) {
					updateEnemy(e);
				} else {
					e.setAttackTimer(0);
					e.addDeadTime();
					if (e.getDeadTime() >= enemyFadeTime) {
						enemies.remove(i);
						enemiesBeaten++;
					}
				}
			}
		}
	}

	private void updateEnemy(Enemy e) {
		e.updateStep();
		e.setMoving(false);
		if (e.getCooldown() > 0) {
			e.setCooldown(e.getCooldown() - 1);
		}

		if (e.getAttackTimer() > 0) {
			e.setAttackTimer(e.getAttackTimer() - 1);
			if (e.getAttackTimer() == enemyHitTime && canEnemyHit(e)) {
				e.attack(hero);
			}
		} else if (e.getCooldown() == 0 && canEnemyHit(e)) {
			e.setAttackTimer(enemyAttackTime);
			e.setCooldown(enemyCooldownTime);
			e.setAttackUp(!isPlayerLevelWithEnemy(e));
		} else if (hero.isAlive()) {
			moveEnemy(e);
		}

		if (!e.flies()) {
			enemyFall(e);
		}
	}

	private void moveEnemy(Enemy e) {
		double dx = playerX + hitWidth / 2.0 - e.getX();
		double dy = playerY + hitHeight - e.getY();
		if (Math.abs(dx) > enemyNoticeRange || Math.abs(dy) > enemyNoticeRange) {
			return;
		}

		if (e.flies()) {
			double moveX = 0;
			double moveY = 0;
			if (dx > enemyStopDistance) {
				moveX = enemyFlySpeed;
			} else if (dx < -enemyStopDistance) {
				moveX = -enemyFlySpeed;
			}
			if (dy > 1) {
				moveY = enemyFlySpeed;
			} else if (dy < -1) {
				moveY = -enemyFlySpeed;
			}
			if (!enemyBlocked(e.getX() + moveX, e.getY())) {
				e.setPosition(e.getX() + moveX, e.getY());
			}
			if (!enemyBlocked(e.getX(), e.getY() + moveY)) {
				e.setPosition(e.getX(), e.getY() + moveY);
			}
			e.setMoving(true);
			return;
		}

		if (Math.abs(dx) < enemyStopDistance || e.getVelocityY() != 0) {
			return;
		}
		double moveX = enemyWalkSpeed;
		double frontX = e.getX() + enemyHitWidth / 2.0;
		if (dx < 0) {
			moveX = -enemyWalkSpeed;
			frontX = e.getX() - enemyHitWidth / 2.0;
		}
		Platform below = getTile((int) (e.getY() / 16), (int) ((frontX + moveX) / 16));
		if (below == null && dy < 16) {
			return;
		}
		if (!enemyBlocked(e.getX() + moveX, e.getY())) {
			e.setPosition(e.getX() + moveX, e.getY());
			e.setMoving(true);
		}
	}

	private boolean enemyBlocked(double x, double feetY) {
		if (!currentRoom.contains(x, feetY - enemyHitHeight / 2.0)) {
			return true;
		}
		int left = (int) ((x - enemyHitWidth / 2.0) / 16);
		int right = (int) ((x + enemyHitWidth / 2.0 - 1) / 16);
		int top = (int) ((feetY - enemyHitHeight) / 16);
		int bottom = (int) ((feetY - 1) / 16);
		for (int row = top; row <= bottom; row++) {
			for (int col = left; col <= right; col++) {
				Platform p = getTile(row, col);
				if (p != null && p.isSolid()) {
					return true;
				}
			}
		}
		return false;
	}

	private void enemyFall(Enemy e) {
		double oldY = e.getY();
		double speed = e.getVelocityY() + level.getBackground().getGravity();
		if (speed > maxFallSpeed) {
			speed = maxFallSpeed;
		}
		double newY = oldY + speed;
		int row = (int) (newY / 16);
		int left = (int) ((e.getX() - enemyHitWidth / 2.0) / 16);
		int right = (int) ((e.getX() + enemyHitWidth / 2.0 - 1) / 16);
		for (int col = left; col <= right; col++) {
			Platform p = getTile(row, col);
			if (p != null && (p.isSolid() || oldY <= p.getY())) {
				e.setPosition(e.getX(), p.getY());
				e.setVelocityY(0);
				return;
			}
		}
		e.setPosition(e.getX(), newY);
		e.setVelocityY(speed);
	}

	private Rectangle getEnemyBox(Enemy e) {
		return new Rectangle((int) (e.getX() - enemyHitWidth / 2.0), (int) (e.getY() - enemyHitHeight), enemyHitWidth, enemyHitHeight);
	}

	private boolean isPlayerLevelWithEnemy(Enemy e) {
		double enemyTop = e.getY() - enemyHitHeight;
		return e.getY() > playerY && enemyTop < playerY + hitHeight;
	}

	//the enemy can hit you on its left, its right and above it, but never below it
	private boolean canEnemyHit(Enemy e) {
		if (!hero.isAlive()) {
			return false;
		}

		double enemyLeft = e.getX() - enemyHitWidth / 2.0;
		double enemyRight = e.getX() + enemyHitWidth / 2.0;
		double enemyTop = e.getY() - enemyHitHeight;
		double enemyCenterY = e.getY() - enemyHitHeight / 2.0;
		double playerCenterY = playerY + hitHeight / 2.0;
		double reach = e.getReach();

		boolean sameColumn = enemyRight > playerX && enemyLeft < playerX + hitWidth;

		if (isPlayerLevelWithEnemy(e)) {
			double gapX = 0;
			if (playerX + hitWidth < enemyLeft) {
				gapX = enemyLeft - (playerX + hitWidth);
			} else if (playerX > enemyRight) {
				gapX = playerX - enemyRight;
			}
			return gapX <= reach;
		}

		if (sameColumn && playerCenterY < enemyCenterY) {
			double gapY = enemyTop - (playerY + hitHeight);
			return gapY <= reach;
		}

		return false;
	}

	private Character makeHero(int index) {
		if (index == 0) {
			return new Mossback();
		} else if (index == 1) {
			return new Croakfang();
		} else if (index == 2) {
			return new Glimmerswarm();
		} else {
			return new Cindertail();
		}
	}

	private int getAim() {
		if (upHeld) {
			return aimUp;
		} else if (dropHeld) {
			return aimDown;
		} else if (faceRight) {
			return aimRight;
		} else {
			return aimLeft;
		}
	}

	private Rune getNearbyRune() {
		double centerX = playerX + hitWidth / 2.0;
		ArrayList<Rune> runes = level.getRunes();
		for (int i = 0; i < runes.size(); i++) {
			Rune r = runes.get(i);
			if (!hero.hasRune(r.getName())) {
				double runeCenterX = r.getX() + worldRuneSize / 2.0;
				boolean closeSideways = Math.abs(runeCenterX - centerX) < 24;
				boolean closeUpDown = r.getY() + worldRuneSize > playerY && r.getY() < playerY + hitHeight;
				if (closeSideways && closeUpDown) {
					return r;
				}
			}
		}
		return null;
	}

	private void pickUpRune() {
		Rune r = getNearbyRune();
		if (r == null) {
			return;
		}
		if (hero.addRune(r)) {
			if (foundAllRunes()) {
				showEndMessage = true;
			}
		}
	}

	private boolean foundAllRunes() {
		for (int i = 0; i < levels.size(); i++) {
			ArrayList<Rune> runes = levels.get(i).getRunes();
			for (int j = 0; j < runes.size(); j++) {
				if (!hero.hasRune(runes.get(j).getName())) {
					return false;
				}
			}
		}
		return true;
	}

	private void pickFromCircle(int number) {
		if (!circle.isOpen()) {
			return;
		}
		if (chain.size() >= maxChain) {
			return;
		}
		Rune picked = circle.pick(number);
		if (picked != null) {
			chain.add(picked);
		}
	}

	private void useCircleKey() {
		if (!circle.isOpen()) {
			chain.clear();
			circle.open(hero.getRuneRing());
		} else {
			castChain();
			circle.close();
			chain.clear();
		}
	}

	private void castChain() {
		if (chain.size() == 0) {
			return;
		}

		int aim = getAim();
		Enemy target = null;
		double gap = -1;
		for (int i = 0; i < enemies.size(); i++) {
			double enemyGap = getEnemyGap(enemies.get(i), aim);
			if (enemyGap >= 0 && (target == null || enemyGap < gap)) {
				target = enemies.get(i);
				gap = enemyGap;
			}
		}
		int distance = 999;
		if (target != null) {
			distance = (int) Math.ceil(gap / spellTile);
			if (distance < 1) {
				distance = 1;
			}
		}

		boolean enoughMana = hero.getMana() >= book.getManaCost(chain.size());
		Spell spell = book.findSpell(chain);
		SpellEffect effect = null;
		if (spell != null) {
			effect = makeEffect(spell, aim, gap);
		}

		if (spell instanceof MeleeSpell) {
			target = null;
			distance = 999;
			Rectangle area = getEffectArea(effect);
			for (int i = 0; i < enemies.size(); i++) {
				Enemy e = enemies.get(i);
				if (target == null && e.isAlive() && area.intersects(getEnemyBox(e))) {
					target = e;
					distance = 1;
				}
			}
		}

		hero.castSpell(chain, book, target, distance);

		if (enoughMana && effect != null) {
			addEffect(effect);
		}
	}

	private Rectangle getEffectArea(SpellEffect effect) {
		Rectangle art = spellArea[effect.getDirection()][effect.getRow()];
		return new Rectangle(effect.getEndX() + art.x, effect.getEndY() + art.y, art.width, art.height);
	}

	//how many pixels away the enemy is in the aim direction, measured from the middle of the player
	//returns -1 if the enemy is dead or isn't in that direction
	private double getEnemyGap(Enemy e, int aim) {
		if (!e.isAlive()) {
			return -1;
		}

		double playerCenterX = playerX + hitWidth / 2.0;
		double playerCenterY = playerY + hitHeight / 2.0;
		double enemyLeft = e.getX() - enemyHitWidth / 2.0;
		double enemyRight = e.getX() + enemyHitWidth / 2.0;
		double enemyTop = e.getY() - enemyHitHeight;
		double enemyBottom = e.getY();
		double enemyCenterX = e.getX();
		double enemyCenterY = e.getY() - enemyHitHeight / 2.0;

		boolean sameHeight = enemyBottom > playerY && enemyTop < playerY + hitHeight;
		boolean sameColumn = enemyRight > playerX && enemyLeft < playerX + hitWidth;

		double gap = -1;
		if (aim == aimRight && sameHeight && enemyCenterX > playerCenterX) {
			gap = Math.max(0, enemyLeft - playerCenterX);
		} else if (aim == aimLeft && sameHeight && enemyCenterX < playerCenterX) {
			gap = Math.max(0, playerCenterX - enemyRight);
		} else if (aim == aimUp && sameColumn && enemyCenterY < playerCenterY) {
			gap = Math.max(0, playerCenterY - enemyBottom);
		} else if (aim == aimDown && sameColumn && enemyCenterY > playerCenterY) {
			gap = Math.max(0, enemyTop - playerCenterY);
		}
		return gap;
	}

	private void addEffect(SpellEffect effect) {
		synchronized (effects) {
			effects.add(effect);
		}
	}

	//gap is how far away the enemy is in the aim direction (-1 if there is no enemy there)
	private SpellEffect makeEffect(Spell spell, int aim, double gap) {
		int row = book.getSpellIndex(spell);
		double playerCenterX = playerX + hitWidth / 2.0;
		double feetY = playerY + hitHeight;
		double bodyY = feetY - hitHeight / 2.0;
		double viewWidth = getViewWidth();
		double half = spellPicture / 2.0;

		double dirX = 0;
		double dirY = 0;
		if (aim == aimLeft) {
			dirX = -1;
		} else if (aim == aimRight) {
			dirX = 1;
		} else if (aim == aimUp) {
			dirY = -1;
		} else {
			dirY = 1;
		}

		if (spell instanceof HealingSpell) {
			return new SpellEffect(row, aimRight, playerCenterX - half, feetY - spellPicture, 0, 0, 0);
		}

		double tiles = 1;
		if (spell instanceof RangedSpell) {
			RangedSpell ranged = (RangedSpell) spell;
			tiles = ranged.getRange();
		}

		if (spell.travels()) {
			double startDistance = spellTile / 2.0;
			double travelDistance = tiles * spellTile - startDistance;
			if (spell instanceof MeleeSpell) {
				travelDistance = spellTile / 2.0;
			}
			double startX = playerCenterX + dirX * startDistance;
			double startY = bodyY + dirY * startDistance;

			double room = 0;
			if (aim == aimLeft) {
				room = startX - cameraX;
			} else if (aim == aimRight) {
				room = cameraX + viewWidth - startX;
			} else if (aim == aimUp) {
				room = startY - cameraY;
			} else {
				room = cameraY + viewHeight - startY;
			}
			if (travelDistance > room) {
				travelDistance = room;
			}
			if (gap >= 0 && spell instanceof RangedSpell && gap - startDistance < travelDistance) {
				travelDistance = gap - startDistance;
			}
			if (travelDistance < 0) {
				travelDistance = 0;
			}

			double speed = spellTile / 12.0;
			int travelTime = (int) (travelDistance / speed);
			return new SpellEffect(row, aim, startX - half, startY - half, dirX * speed, dirY * speed, travelTime);
		} else {
			double distance = tiles * spellTile;
			if (gap >= 0 && spell instanceof RangedSpell && gap < distance) {
				if (dirY == 0) {
					distance = gap + enemyHitWidth / 2.0;
				} else {
					distance = gap + enemyHitHeight / 2.0;
				}
			}
			double centerX = playerCenterX + dirX * distance;
			double centerY = feetY - half;
			if (dirY != 0) {
				centerY = bodyY + dirY * distance;
			}
			if (centerX < cameraX + half) {
				centerX = cameraX + half;
			}
			if (centerX > cameraX + viewWidth - half) {
				centerX = cameraX + viewWidth - half;
			}
			if (centerY < cameraY + half) {
				centerY = cameraY + half;
			}
			if (centerY > cameraY + viewHeight - half) {
				centerY = cameraY + viewHeight - half;
			}
			return new SpellEffect(row, aim, centerX - half, centerY - half, 0, 0, 0);
		}
	}

	private void updateEffects() {
		synchronized (effects) {
			for (int i = effects.size() - 1; i >= 0; i--) {
				effects.get(i).update();
				if (effects.get(i).isFinished()) {
					effects.remove(i);
				}
			}
		}
	}

	private void drawEffects(Graphics2D g2d, double zoom) {
		int size = (int) Math.round(spellPicture * zoom);
		synchronized (effects) {
			for (int i = 0; i < effects.size(); i++) {
				SpellEffect e = effects.get(i);
				BufferedImage picture = spellFrames[e.getDirection()][e.getRow()][e.getFrame()];
				if (picture != null) {
					int sx = (int) Math.round((e.getX() - cameraX) * zoom);
					int sy = (int) Math.round((e.getY() - cameraY) * zoom);
					g2d.drawImage(picture, sx, sy, size, size, null);
				}
			}
		}
	}

	private void drawWorldRunes(Graphics2D g2d, double zoom) {
		Rune nearby = getNearbyRune();
		int size = (int) Math.round(worldRuneSize * zoom);
		ArrayList<Rune> runes = level.getRunes();
		for (int i = 0; i < runes.size(); i++) {
			Rune r = runes.get(i);
			if (!hero.hasRune(r.getName())) {
				int sx = (int) Math.round((r.getX() - cameraX) * zoom);
				int sy = (int) Math.round((r.getY() - cameraY) * zoom);
				g2d.drawImage(runeFrames[r.getSpriteRow()][runeFrame], sx, sy, size, size, null);
				if (r == nearby) {
					g2d.setColor(new Color(245, 238, 215));
					g2d.setFont(new Font("Arial", Font.BOLD, size / 2));
					drawCentered(g2d, "E", sx + size / 2, sy - size / 4);
				}
			}
		}
	}

	private void drawEnemies(Graphics2D g2d, double zoom) {
		synchronized (enemies) {
			for (int i = 0; i < enemies.size(); i++) {
				drawEnemy(g2d, zoom, enemies.get(i));
			}
		}
	}

	private void drawEnemy(Graphics2D g2d, double zoom, Enemy enemy) {
		int spriteSize = (int) Math.round(characterFrameSize * zoom / imageScale);
		int screenX = (int) Math.round((enemy.getX() - cameraX) * zoom);
		int feetY = (int) Math.round((enemy.getY() - cameraY) * zoom);

		int column = enemyLeftColumn + enemy.getStep();
		if (playerX + hitWidth / 2.0 > enemy.getX()) {
			column = enemyRightColumn + enemy.getStep();
		}
		if (enemy.isAlive() && enemy.getAttackTimer() > 0) {
			int swing = 0;
			if (enemy.getAttackTimer() <= enemyHitTime) {
				swing = 1;
			}
			if (enemy.getAttackTimer() <= enemyRecoverTime) {
				swing = 2;
			}
			boolean playerOnRight = playerX + hitWidth / 2.0 > enemy.getX();
			if (enemy.isAttackUp() && playerOnRight) {
				column = enemyUpRightColumn + swing;
			} else if (enemy.isAttackUp()) {
				column = enemyUpLeftColumn + swing;
			} else if (swing == 2 && playerOnRight) {
				column = enemyRecoverRightColumn;
			} else if (swing == 2) {
				column = enemyRecoverLeftColumn;
			} else if (playerOnRight) {
				column = enemyRightColumn + enemyAttackColumn + swing;
			} else {
				column = enemyLeftColumn + enemyAttackColumn + swing;
			}
		}

		Composite oldComposite = g2d.getComposite();
		if (!enemy.isAlive()) {
			int dead = enemy.getDeadTime();
			if (dead >= enemyFadeTime) {
				return;
			}
			float alpha = 1.0f - dead / (float) enemyFadeTime;
			g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
			feetY = feetY + (int) Math.round(dead * zoom / 8);
		}

		BufferedImage picture = enemyFrames[enemy.getType()][column];
		if (picture != null) {
			g2d.drawImage(picture, screenX - spriteSize / 2, feetY - spriteSize, spriteSize, spriteSize, null);
		}
		g2d.setComposite(oldComposite);

		if (enemy.isAlive()) {
			g2d.setFont(new Font("Arial", Font.BOLD, getHeight() / 50));
			g2d.setColor(new Color(0, 0, 0, 140));
			drawCentered(g2d, enemyNames[enemy.getType()], screenX + 2, feetY - spriteSize + 2);
			g2d.setColor(new Color(245, 238, 215));
			drawCentered(g2d, enemyNames[enemy.getType()], screenX, feetY - spriteSize);

			if (enemy.getHp() < enemy.getMaxHp()) {
				int barWidth = spriteSize / 2;
				int barHeight = Math.max(4, getHeight() / 120);
				int barX = screenX - barWidth / 2;
				int barY = feetY - spriteSize + getHeight() / 40;
				g2d.setColor(new Color(0, 0, 0, 160));
				g2d.fillRect(barX - 1, barY - 1, barWidth + 2, barHeight + 2);
				g2d.setColor(new Color(190, 60, 50));
				g2d.fillRect(barX, barY, barWidth * enemy.getHp() / enemy.getMaxHp(), barHeight);
			}
		}
	}

	private void drawHud(Graphics2D g2d) {
		int w = getWidth();
		int h = getHeight();
		int barWidth = w / 5;
		int barHeight = h / 34;
		int x = w / 40;
		int y = h / 30;

		g2d.setFont(new Font("Arial", Font.BOLD, barHeight * 3 / 4));
		drawBar(g2d, x, y, barWidth, barHeight, hero.getHp(), hero.getMaxHp(), new Color(190, 60, 50), "HP");
		drawBar(g2d, x, y + barHeight * 3 / 2, barWidth, barHeight, hero.getMana(), hero.getMaxMana(), new Color(70, 120, 220), "Mana");
		g2d.setColor(Color.WHITE);
		g2d.drawString("Enemies beaten: " + enemiesBeaten, x, y + barHeight * 4);

		ArrayList<Rune> ring = hero.getRuneRing();
		int icon = h / 18;
		int gap = icon / 6;
		for (int i = 0; i < ring.size(); i++) {
			int iconX = w - w / 40 - (i + 1) * (icon + gap);
			g2d.setColor(new Color(0, 0, 0, 120));
			g2d.fillRect(iconX, y, icon, icon);
			g2d.drawImage(runeFrames[ring.get(i).getSpriteRow()][runeFrame], iconX, y, icon, icon, null);
		}
	}

	private void drawBar(Graphics2D g2d, int x, int y, int barWidth, int barHeight, int value, int maxValue, Color color, String label) {
		g2d.setColor(new Color(0, 0, 0, 160));
		g2d.fillRect(x - 2, y - 2, barWidth + 4, barHeight + 4);
		g2d.setColor(color);
		g2d.fillRect(x, y, barWidth * value / maxValue, barHeight);
		g2d.setColor(Color.WHITE);
		g2d.drawString(label + " " + value + "/" + maxValue, x + barHeight / 3, y + barHeight * 3 / 4);
	}

	private void drawRuneCircle(Graphics2D g2d, int centerX, int centerY, int spriteSize) {
		int radius = spriteSize;
		int icon = spriteSize * 2 / 5;
		int margin = radius + icon;
		if (centerX < margin) {
			centerX = margin;
		}
		if (centerX > getWidth() - margin) {
			centerX = getWidth() - margin;
		}
		if (centerY < margin) {
			centerY = margin;
		}
		if (centerY > getHeight() - margin) {
			centerY = getHeight() - margin;
		}

		g2d.setColor(new Color(20, 18, 30, 150));
		g2d.fillOval(centerX - radius - icon / 2, centerY - radius - icon / 2, (radius + icon / 2) * 2, (radius + icon / 2) * 2);
		g2d.setColor(new Color(150, 130, 96, 200));
		g2d.setStroke(new BasicStroke(2));
		g2d.drawOval(centerX - radius, centerY - radius, radius * 2, radius * 2);

		g2d.setFont(new Font("Arial", Font.BOLD, icon / 3));
		for (int i = 0; i < circle.getRuneCount(); i++) {
			double angle = Math.toRadians(circle.getAngle(i));
			int x = centerX + (int) (Math.cos(angle) * radius);
			int y = centerY + (int) (Math.sin(angle) * radius);
			Rune r = circle.getRune(i);
			g2d.drawImage(runeFrames[r.getSpriteRow()][runeFrame], x - icon / 2, y - icon / 2, icon, icon, null);
			if (!circle.isSpinning()) {
				g2d.setColor(new Color(245, 238, 215));
				drawCentered(g2d, "" + (i + 1), x, y + icon / 2 + icon / 3);
			}
		}

		int small = icon * 3 / 4;
		int startX = centerX - chain.size() * small / 2;
		for (int i = 0; i < chain.size(); i++) {
			g2d.drawImage(runeFrames[chain.get(i).getSpriteRow()][runeFrame], startX + i * small, centerY - small / 2, small, small, null);
		}
	}

	private void drawExploring(Graphics2D g2d) {
		int w = getWidth();
		int h = getHeight();

		g2d.setColor(Color.BLACK);
		g2d.fillRect(0, 0, w, h);
		if (level == null) {
			return;
		}

		g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
		double zoom = getZoom();

		level.getBackground().draw(g2d, cameraX, cameraY, zoom, w, h);

		drawWorldRunes(g2d, zoom);
		drawEnemies(g2d, zoom);

		int dir = facing;
		if (!onGround) {
			if (velocityY < 0) {
				if (facing == dirRight) {
					dir = dirJumpRight;
				} else if (facing == dirLeft) {
					dir = dirJumpLeft;
				} else {
					dir = dirJumpFront;
				}
			} else {
				if (facing == dirRight) {
					dir = dirFallRight;
				} else if (facing == dirLeft) {
					dir = dirFallLeft;
				} else {
					dir = dirFallFront;
				}
			}
		}

		int spriteSize = (int) Math.round(characterFrameSize * zoom / imageScale);
		int playerScreenX = (int) Math.round((playerX + hitWidth / 2.0 - cameraX) * zoom);
		int feetScreenY = (int) Math.round((playerY + hitHeight - cameraY) * zoom);
		g2d.drawImage(frames[explorerRow][dir * 2 + animStep], playerScreenX - spriteSize / 2, feetScreenY - spriteSize, spriteSize, spriteSize, null);

		level.getBackground().drawEffects(g2d, cameraX, cameraY, zoom, w, h, playerScreenX, feetScreenY - spriteSize / 3);
		drawEffects(g2d, zoom);

		if (currentRoom != null) {
			int roomLeft = (int) Math.round((currentRoom.getX() - cameraX) * zoom);
			int roomTop = (int) Math.round((currentRoom.getY() - cameraY) * zoom);
			int roomRight = (int) Math.round((currentRoom.getX() + currentRoom.getWidth() - cameraX) * zoom);
			int roomBottom = (int) Math.round((currentRoom.getY() + currentRoom.getHeight() - cameraY) * zoom);
			g2d.setColor(Color.BLACK);
			if (roomLeft > 0) {
				g2d.fillRect(0, 0, roomLeft, h);
			}
			if (roomRight < w) {
				g2d.fillRect(roomRight, 0, w - roomRight, h);
			}
			if (roomTop > 0) {
				g2d.fillRect(0, 0, w, roomTop);
			}
			if (roomBottom < h) {
				g2d.fillRect(0, roomBottom, w, h - roomBottom);
			}
		}

		if (fadeOutTimer > 0) {
			g2d.setColor(new Color(0, 0, 0, (fadeTime - fadeOutTimer) * 255 / fadeTime));
			g2d.fillRect(0, 0, w, h);
		} else if (fadeTimer > 0) {
			g2d.setColor(new Color(0, 0, 0, fadeTimer * 255 / fadeTime));
			g2d.fillRect(0, 0, w, h);
		}

		if (titleTimer > 0) {
			int alpha = 255;
			if (titleTimer > titleTime - 100) {
				alpha = (titleTime - titleTimer) * 255 / 100;
			}
			if (titleTimer < 150) {
				alpha = titleTimer * 255 / 150;
			}
			String name = level.getBackground().getDisplayName();
			g2d.setFont(new Font("Serif", Font.BOLD, h / 14));
			g2d.setColor(new Color(0, 0, 0, alpha / 2));
			drawCentered(g2d, name, w / 2 + 3, h / 4 + 3);
			g2d.setColor(new Color(245, 238, 215, alpha));
			drawCentered(g2d, name, w / 2, h / 4);
			g2d.fillRect(w / 2 - w / 8, h / 4 + h / 40, w / 4, 3);
		}

		drawHud(g2d);
		if (circle.isOpen()) {
			drawRuneCircle(g2d, playerScreenX, feetScreenY - spriteSize / 2, spriteSize);
		}

		g2d.setColor(new Color(245, 238, 215, 170));
		g2d.setFont(new Font("Arial", Font.PLAIN, h / 55));
		drawCentered(g2d, "A/D walk     SPACE jump     C rune circle (then 1-9 to pick, C to cast)     E pick up rune     hold W or S to aim     Q character select", w / 2, h - h / 40);

		if (showEndMessage) {
			drawEndMessage(g2d);
		}
	}

	private void drawEndMessage(Graphics2D g2d) {
		int w = getWidth();
		int h = getHeight();
		int boxWidth = w / 2;
		int boxHeight = h / 3;
		int boxX = w / 2 - boxWidth / 2;
		int boxY = h / 2 - boxHeight / 2;

		g2d.setColor(new Color(0, 0, 0, 120));
		g2d.fillRect(0, 0, w, h);
		g2d.setColor(new Color(25, 22, 30, 235));
		g2d.fillRect(boxX, boxY, boxWidth, boxHeight);
		g2d.setColor(new Color(245, 238, 215));
		g2d.drawRect(boxX, boxY, boxWidth, boxHeight);

		g2d.setFont(new Font("Serif", Font.BOLD, h / 18));
		drawCentered(g2d, "You found every rune!", w / 2, boxY + boxHeight / 4);
		g2d.setFont(new Font("Arial", Font.PLAIN, h / 40));
		drawCentered(g2d, "There's nothing left to explore for now,", w / 2, boxY + boxHeight / 2 - h / 60);
		drawCentered(g2d, "but you can keep trying new rune combos.", w / 2, boxY + boxHeight / 2 + h / 60);
		g2d.setFont(new Font("Arial", Font.BOLD, h / 36));
		drawCentered(g2d, "Press Q to go back to the main menu", w / 2, boxY + boxHeight * 3 / 4);
		drawCentered(g2d, "Press any other key to keep playing", w / 2, boxY + boxHeight * 3 / 4 + h / 25);
	}

	  private void handleExploreInput(KeyEvent e) {
	  	int key = e.getKeyCode();

	  	if (showEndMessage) {
	  		showEndMessage = false;
	  		if (key == KeyEvent.VK_Q) {
	  			circle.close();
	  			chain.clear();
	  			currentScreen = charSelectScreen;
	  		}
	  		return;
	  	}

	  	if (key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A) {
	  		leftHeld = true;
	  	} else if (key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D) {
	  		rightHeld = true;
	  	} else if (key == KeyEvent.VK_SPACE) {
	  		if (!jumpHeld) {
	  			jumpQueued = true;
	  		}
	  		jumpHeld = true;
	  	} else if (key == KeyEvent.VK_DOWN || key == KeyEvent.VK_S) {
	  		if (!dropHeld) {
	  			if (downTapTimer > 0) {
	  				dropTimer = 20;
	  				downTapTimer = 0;
	  			} else {
	  				downTapTimer = 60;
	  			}
	  		}
	  		dropHeld = true;
	  	} else if (key == KeyEvent.VK_UP || key == KeyEvent.VK_W) {
	  		upHeld = true;
	  	} else if (key == KeyEvent.VK_C) {
	  		useCircleKey();
	  	} else if (key == KeyEvent.VK_E) {
	  		pickUpRune();
	  	} else if (key == KeyEvent.VK_BACK_SPACE) {
	  		circle.close();
	  		chain.clear();
	  	} else if (key >= KeyEvent.VK_1 && key <= KeyEvent.VK_9) {
	  		pickFromCircle(key - KeyEvent.VK_1 + 1);
	  	} else if (key == KeyEvent.VK_Q) {
	  		circle.close();
	  		chain.clear();
	  		currentScreen = charSelectScreen;
	  	}
	  }

	  @Override
	  public void mouseDragged(MouseEvent e) {
		// TODO Auto-generated method stub
	//	throw new UnsupportedOperationException("Unimplemented method 'mouseDragged'");
		//System.out.println("mouse dragged");
	  
}

	  @Override
	  public void mouseMoved(MouseEvent e) {
		// TODO Auto-generated method stub
		//throw new UnsupportedOperationException("Unimplemented method 'mouseMoved'");
		//System.out.println("mouse moved");
	  }

	  @Override
	  public void mouseClicked(MouseEvent e) {
		// TODO Auto-generated method stub
		//throw new UnsupportedOperationException("Unimplemented method 'mouseClicked'");
		//System.out.println("mouse clicked");

	  }

	  @Override
	  public void mousePressed(MouseEvent e) {
		// TODO Auto-generated method stub
		//throw new UnsupportedOperationException("Unimplemented method 'mousePressed'");
		//System.out.println("mouse pressed");
	  }

	  @Override
	  public void mouseReleased(MouseEvent e) {
		// TODO Auto-generated method stub
		//throw new UnsupportedOperationException("Unimplemented method 'mouseReleased'");
	  }

	  @Override
	  public void mouseEntered(MouseEvent e) {
		// TODO Auto-generated method stub
		////throw new UnsupportedOperationException("Unimplemented method 'mouseEntered'");
	  }

	  @Override
	  public void mouseExited(MouseEvent e) {
		// TODO Auto-generated method stub
		//throw new UnsupportedOperationException("Unimplemented method 'mouseExited'");
	  }

	  @Override
	  public void mouseWheelMoved(MouseWheelEvent e) {
		//System.out.println("mouse wheel scroll amt" +e.getScrollAmount());
		//System.out.println("mouse wheel scroll rotation" +e.getWheelRotation());
		//System.out.println("mouse wheel scroll rotation perc" +e.getPreciseWheelRotation());

		if (currentScreen == spellbookScreen) {
			spellbookScroll = spellbookScroll + (int) (e.getPreciseWheelRotation() * getHeight() / 12);
		}
	  }

	  @Override
	  public void keyTyped(KeyEvent e) {
		// TODO Auto-generated method stub
		//throw new UnsupportedOperationException("Unimplemented method 'keyTyped'");
	  }

	  @Override
	  public void keyPressed(KeyEvent e) {
		if (e.getKeyCode() == KeyEvent.VK_ESCAPE) {
			writeToFile();
			System.exit(0);
		}

		switch (currentScreen) {
			case charSelectScreen:
				handleCharacterSelectInput(e);
				break;
			case spellbookScreen:
				handleSpellbookInput(e);
				break;
			case exploreScreen:
				handleExploreInput(e);
				break;
		}
	  }

	  private void handleCharacterSelectInput(KeyEvent e) {
	  	int key = e.getKeyCode();

	  	if (key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A || key == KeyEvent.VK_UP || key == KeyEvent.VK_W) {
	  		selectedIndex = (selectedIndex - 1 + roster.length) % roster.length;
	  		spinCounter = 0;
	  	} else if (key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D || key == KeyEvent.VK_DOWN || key == KeyEvent.VK_S) {
	  		selectedIndex = (selectedIndex + 1) % roster.length;
	  		spinCounter = 0;
	  	} else if (key == KeyEvent.VK_B) {
	  		openSpellbook();
	  	} else if (key == KeyEvent.VK_ENTER) {
	  		startExploring();
	  	}
	  }

	  private void handleSpellbookInput(KeyEvent e) {
	  	int key = e.getKeyCode();

	  	if (key == KeyEvent.VK_UP || key == KeyEvent.VK_W) {
	  		upHeld = true;
	  	} else if (key == KeyEvent.VK_DOWN || key == KeyEvent.VK_S) {
	  		downHeld = true;
	  	} else if (key == KeyEvent.VK_B || key == KeyEvent.VK_BACK_SPACE) {
	  		currentScreen = charSelectScreen;
	  	}
	  }

	  @Override
	  public void keyReleased(KeyEvent e) {
		int key = e.getKeyCode();
		if (key == KeyEvent.VK_UP || key == KeyEvent.VK_W) {
			upHeld = false;
		} else if (key == KeyEvent.VK_DOWN || key == KeyEvent.VK_S) {
			downHeld = false;
		}

		if (key == KeyEvent.VK_LEFT || key == KeyEvent.VK_A) {
			leftHeld = false;
		} else if (key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_D) {
			rightHeld = false;
		} else if (key == KeyEvent.VK_SPACE) {
			jumpHeld = false;
		}
		if (key == KeyEvent.VK_DOWN || key == KeyEvent.VK_S) {
			dropHeld = false;
		}
	  }

}
