/* MyLabel.java */

import java.awt.*;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableColumnModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableModel;
import java.awt.event.*;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.util.Date;
import java.util.Enumeration;
import java.util.Hashtable;
import java.util.StringTokenizer;
import java.util.Vector;
 
/**
 * Diese Klasse ist eine visuelle Komponente (Bildlaufleiste).
  */
/*--------------------------------------------------------------------------*/
public class MessenMiniesLabel extends Container
                               implements ScrollPaneConstants,
                                          MouseListener,
                                          MouseMotionListener       {
/*--------------------------------------------------------------------------*/
  private static final long serialVersionUID = 1L;
                                        /** Hauptklasse                     */
  private Miniplaner miniplaner = null;
  private JTable table = null;
                              /** menge.x  Anzahl Messen       (columns - 2)      
                               *  menge.y  Anzahl Ministranten (rows)       */
  private Point menge;
                              /** showLabel als Dialog = true               */
  private boolean dia = false; 
                              /** Koordinaten von allen Tabellenfelder      */
  private  Hashtable koordinaten = new Hashtable();
                              /** Table Session Nr., so lange die Table
                               *  Session Nr. unverändert bleibt,
                               *  bleiben auch die Koordinaten der Zellen gleich.
                               *  Das wird erreicht durch :
                               *  - setResizingAllowed(false);
                               *  - setReorderingAllowed(false);            */
  private int tableSession = 1;
                              /** lfd. Table Session Nr. von HauptPanel     */
  private int tableSessionLfdNr = 3;
  
                              /** Font für Tabelle                          */
  private Font tableFont = null;
                              /** Mass eines Feldes                         */
  private Point u_labelsize = new Point(0,0);
                              /** Platz zwischen den Feldern                */
  private Point u_labeldiff = new Point(0,0);
                              /** Masse für felder oben                     */
  private int u_upheight[] = new int[3];
                              /** Masse für Felder links                    */
  private int u_leftwidth[] = new int[2];

                              /** (ab Column 2 ) Header (erste 4 Zeilen)
                               *  Messe : Datum
                               *        : Tag 
                               *        : Uhrzeit Stunde
                               *        : Uhrzeit Minute                    */
  private String u_textup[] = new String[MinieSize.NUMBER_MESSEN];
                              /** (ab Column 2 ) Header (5. Zeile)
                               *  Messe : Anzahl vorgegebene Ministranten,
                               *          mit Weihrauch                     */
  private String u_textup2[] = new String[u_textup.length];
                              /** (ab Column 2 ) Header (6. Zeile)
                               *  Messe : aktuelle Anzahl ausgewählte
                               *          Ministranten , mit Weihrauch      */
  private String u_textupzaehl[] = new String[u_textup.length];
                              /** (ab Column 2 ) Header (5 und 6. Zeile)
                               *  Messe : Background Farben
                               *         für Anzahl Ministranten            */
  private Color u_backcolorupzaehl[] = new Color[u_textupzaehl.length];
      
                              /** (column 0) Row
                               *  Ministranten-Text 
                               *  links in der Table) Index 0,0 1...       */
  private String u_textleft[] = new String[MinieSize.NUMBER_MINIES];
                                /** (Column 1) Row
                                 *  Zähler der Messen pro Ministrant mit, ohne
                               *  Weihrauch          */
  private String u_textleftzaehl[] = new String[u_textleft.length];
                                /** (Column 1) Row
                                 *  Background Farben für Ministrantenzähler */
  private Color u_backcolorleftzaehl[] = new Color[u_textleft.length];
  
                                 /** (ab Column 2) Row (Anzahl-Messen * Anzahl Ministranten)
                                 *  Text-Vorbelegung : X =  */
  private String u_textfelder[][] = new String[u_textup.length][u_textleft.length];//Texte im Felderfeld

                             /** Background Farben ???????????????          */
  private Color u_backcolorfelder[][] = new Color[u_textup.length][u_textleft.length];
                              /** Farben Ministranten horizontal            */
  private Color u_hlinecolor[] = new Color[u_textleft.length];
                              /** Farben Messen vertikal                    */
  private Color u_vlinecolor[] = new Color[u_textup.length];
                              /** Standard Farbe                            */
  private Color u_normfeldercolor;
                              /** Spalte mit Überschrift Ministrantenname   */
  private TableColumn tableColumn0 = null;
                              /** Text Überschrift Ministrantenname         */
  private String textColumn0 = new String ("");
                              /** aktuelle Maus-Position : Column (Spalte)  */
  private int mouseColumn = - 1;
                              private int activeMesseColumn = -1;
                              /** aktuelle Maus-Position : Row (Zeile)*/
  private int mouseRow = - 1;
  private int firstRowIndex = - 1;  /* Test MouseButton.LEFT */
                              /* firstIndex bei ListSelectionHandlerColumn
                               * (bei MouseButton wird einmal gestartet)    */
  private int firstColumnIndex = - 1;
                              /** Zeilenende                                */
  private String lineSeparator;
  private Container panel = null;       /* Ausgabe Container Hauptfenster   */
  
                              /** Table Parameter                           */
  private String schriftart = "";       /* Schriftart      setFont()        */
  private int schriftgroesse = 0;       /* Schriftgroesse  setFont()        */
  private int feldbreite = 0;           /* Feldbreite      new TableColumn()*/
  private int breiteabstand = 0;        /* Breite-Abstand  setColumnMargin()*/
  private int hoeheabstand = 0;         /* Höhe-Abstand    setRowMargin()   */
  private int feldhoehe = 0;            /* Feldhöhe        setRowHeight()   */
  private int namensfeldbreite = 0;     /* Namensfeldbreite 1. TableColumn()*/
  private int messenfeldbreite = 0;     /* Messenfeldbreite 2. TableColumn()*/
                              /** Name und Zeile delimiter ","              */
  private String linelim = new String (",");
                              /** Zeile Ergänzung  " "                      */
  private String linebla = new String (" ");
                              /** Länge Tabulator 1                         */
  private int TAB1 = 12;
                              /** Länge Tabulator 2                         */
  private int TAB2 = 7;
                              /** maximale Zeilenlänge beim Drucken         */
  private int MAXLINE = 90;
                              /** Rand oben beim DruckAusgabe-Bild in Pixel */
  private int DRUCK_RAND_OBEN = 8; 
                              /** Rand links beim DruckAusgabe-Bild in Pixel*/
  private int DRUCK_RAND_LINKS = 25;
    
  /*========================================================================*/
  public MessenMiniesLabel(JFrame owner, Container panel)     {
  /*========================================================================*/
    miniplaner = (Miniplaner)owner;
    this.panel = panel;                 /* Ausgabe Container Hauptfenster   */
    lineSeparator = System.getProperty("line.separator");
                                              /* Farben auf Standard setzen */
    u_normfeldercolor = Color.WHITE;
    for (int x = 0; x < u_backcolorleftzaehl.length; x++)
      u_backcolorleftzaehl[x] = u_normfeldercolor;
    for (int x = 0; x < u_backcolorupzaehl.length; x++)
      u_backcolorupzaehl[x] = u_normfeldercolor;
    for (int x = 0; x < u_backcolorfelder.length; x++)
      for (int y = 0; y < u_backcolorfelder[x].length; y++)
        u_backcolorfelder[x][y] = u_normfeldercolor;
    for (int x = 0; x < u_vlinecolor.length; x++)
      u_vlinecolor[x] = this.getBackground();
    for (int x = 0; x < u_hlinecolor.length; x++)
      u_hlinecolor[x] = this.getBackground();
        
                                                   /* Texte auf leer setzen */
    for (int x = 0; x < u_textleft.length;x++)
      u_textleft[x] = "";                            /* Ministranten        */
    for (int x = 0; x < u_textleftzaehl.length;x++)
      u_textleftzaehl[x] = "";                       /* Anz. Auswahl Messe  */
    for (int x = 0; x < u_textup.length;x++)
      u_textup[x] = "";
    for (int x = 0; x < u_textup2.length;x++)
      u_textup2[x] = "";
    for (int x = 0; x < u_textupzaehl.length;x++)
      u_textupzaehl[x] = "";
    for (int x = 0; x < u_textfelder.length;x++)
      for (int y = 0; y < u_textfelder[x].length;y++)
        u_textfelder[x][y] = "";

    menge = new Point(0,100);
  }
 
    /**
     * Verändern aller Größen für neue Ansicht
     */

  /*========================================================================*/
    public void setSizes(String schriftart,
                         int schriftgroesse,
                         int feldbreite,
                         int feldhoehe,
                         int breiteabstand,
                         int hoeheabstand,
                         int namensfeldbreite,
                         int messenfeldbreite)    {
  /*========================================================================*/
    this.schriftart = schriftart;
    this.schriftgroesse = schriftgroesse;
    this.feldbreite = feldbreite;
    this.breiteabstand = breiteabstand;
    this.hoeheabstand = hoeheabstand;
    this.feldhoehe = feldhoehe;
    this.namensfeldbreite = namensfeldbreite;
    this.messenfeldbreite = messenfeldbreite;
    
    tableFont = new Font(schriftart, Font.PLAIN, schriftgroesse);
    FontMetrics fontm = getFontMetrics(tableFont);
                                      /* Maße aller der Felder für Ausdruck */
    u_labelsize.x = feldbreite;
    u_labelsize.y = feldhoehe;
    u_labeldiff.x = breiteabstand;
    u_labeldiff.y = hoeheabstand;
    u_upheight[2] = feldhoehe * 2;       /* Höhe 2 Messe-Überschrift-Zeilen */
    int ih = fontm.getHeight();
                                         /* Höhe 4 Messe-Überschrift-Zeilen */
    u_upheight[1] = u_upheight[2] + ih*2 + u_labeldiff.y;
                                 /* gesamte Höhe 6 Messe-Überschrift-Zeilen */
    u_upheight[0] = u_upheight[1]+ u_upheight[2]; 
    u_leftwidth[1] = namensfeldbreite; 
    u_leftwidth[0] = u_leftwidth[1] + ih*3 + ih*2;
                                      /* wegen Auflösung-Unterschied zwischen
                                       *  Bildschirm und Drucker,
                                       *   wird hier pauschal / 2 probiert  */
    u_labelsize.x = (u_labelsize.x / 3) * 2;
    u_labelsize.y = (u_labelsize.y / 3) * 2;
    u_labeldiff.x = (u_labeldiff.x / 3) * 2;
    u_labeldiff.y = (u_labeldiff.y  / 3) * 2;
    u_upheight[2] = (u_upheight[2] / 3) * 2; 
    u_upheight[1] = (u_upheight[1] / 3) * 2;
    u_upheight[0] = (u_upheight[0] / 3) * 2;
    u_leftwidth[1] = (u_leftwidth[1] / 2);
    u_leftwidth[0] = (u_leftwidth[0] / 2);
  }
    
  /**
   * Schriftart
   */
  /*========================================================================*/
  public String getSchriftart() {
  /*========================================================================*/
    return (schriftart);
  }
  /**
   * Schriftgröße
   */
  /*========================================================================*/
  public int getSchriftgroesse() {
  /*========================================================================*/
    return (schriftgroesse);
  }
  /**
   * Feldbreite
   */
  /*========================================================================*/
  public int getFeldbreite() {
  /*========================================================================*/
    return (feldbreite);
  }
  /*========================================================================*/
  public int getFeldhoehe() {
  /*========================================================================*/
    return (feldhoehe);
  }
  /**
   * Breite - Abstand
   */
  /*========================================================================*/
  public int getBreiteabstand() {
  /*========================================================================*/
    return (breiteabstand);
  }
   /**
   * Höhe - Abstand
   */
  /*========================================================================*/
  public int getHoeheabstand() {
  /*========================================================================*/
    return (hoeheabstand);
  }
  /**
   * Breite - Abstand
   */
  /*========================================================================*/
  public int getMessenfeldbreite() {
  /*========================================================================*/
    return (messenfeldbreite);
  }
  /**
   * Namensfeldbreite
   */
  /*========================================================================*/
  public int getNamensfeldbreite() {
  /*========================================================================*/
    return (namensfeldbreite);
  }

  /*========================================================================*/
  public Point getLabelSize()    {
  /*========================================================================*/
    return(u_labelsize);
  }
  
   /*========================================================================*/
  public Point getLabelDiff()    {
  /*========================================================================*/
    return(u_labeldiff);
  }
  
  /*========================================================================*/
  public int getLeftWidth()    {
  /*========================================================================*/
    return(u_leftwidth[1]);
  }
  
  /*========================================================================*/
  public int getTotalLeftWidth() {
  /*========================================================================*/
    return(u_leftwidth[0]);
  }
  
  /*========================================================================*/
  public int getUpHeight()    {
  /*========================================================================*/
    return(u_upheight[2]);
  }
  
  /*========================================================================*/
  public int getTotalUpHeight()    {
  /*========================================================================*/
    return(u_upheight[0]);
  }


    /**
     * setzt die Texte überall
     */
  /*========================================================================*/
    public void setTextAll (String TextLeft[],
    		                String TextLeftZaehl[],
                            Color BackcolorLeftZaehl[],
                            String TextUp[],
                            String TextUp2[],
                            String TextUpZaehl[],
                            Color BackcolorUpZaehl[],
                            String TextFelder[][],
                            Color Background[][])
                                  throws Exception     {
  /*========================================================================*/
                      /* Fehler, falls die Dimensionen nicht zusammenpassen */
    if ((TextLeft.length != TextLeftZaehl.length)      ||
    	(TextLeft.length != BackcolorLeftZaehl.length) || 
    	(TextLeft.length != TextFelder[0].length)      || 
    	(TextLeft.length != Background[0].length)      ||
        (TextUp.length != TextUp2.length)              || 
        (TextUp.length != TextUpZaehl.length)          || 
        (TextUp.length != BackcolorUpZaehl.length)     || 
        (TextUp.length != TextFelder.length)           || 
        (TextUp.length != Background.length)           ||  
        (TextUp.length > u_textup.length)              || 
        (TextLeft.length > u_textleft.length))
      throw new Exception(); 
                                           /* Strings in die dafür vorgesehen Plätze 
                                            * schreiben(schreiben bis Ende, 
                                            * um mit leer zu überschreiben) */
    for (int x  = 0; x < TextLeft.length; x++)
      u_textleft[x] = TextLeft[x];
    for (int x  = 0; x < TextLeftZaehl.length; x++)
      u_textleftzaehl[x] = TextLeftZaehl[x];
    for (int x  = 0; x < TextUp.length; x++)
      u_textup[x] = TextUp[x];
    for (int x  = 0; x < TextUp2.length; x++)
      u_textup2[x] = TextUp2[x];
    for (int x  = 0; x < TextUpZaehl.length; x++)
      u_textupzaehl[x] = TextUpZaehl[x];
    for (int x = 0; x < TextFelder.length;x++)
      for (int y = 0; y < TextFelder[0].length; y++)
        u_textfelder[x][y] = TextFelder[x][y];
        //Farben müssen auch noch eingeschrieben werden
    for (int x = 0; x < BackcolorLeftZaehl.length; x++)
      u_backcolorleftzaehl[x] = BackcolorLeftZaehl[x];
    for (int x = 0; x < BackcolorUpZaehl.length; x++)
      u_backcolorupzaehl[x] = BackcolorUpZaehl[x];
    for (int x = 0; x < Background.length;x++)
      for (int y = 0; y < Background[0].length; y++)
        u_backcolorfelder[x][y] = Background[x][y];
        
                        /* jetzt weiß man, wieviele Einträge es gibt:
                         * Bestimmung der Anzahl linken und oberen Einträge */
    menge.x = u_textup.length;                       /* Anzahl Messen       */
    menge.y = u_textleft.length;                     /* Anzahl Ministranten */
    for (int x = 0; x < u_textup.length; x++)
      if (u_textup[x].equals("")) {
        menge.x = x;                                 /* Anzahl Messen       */
        break;
      }
    for (int x = 0; x < u_textleft.length; x++)
      if (u_textleft[x].equals(""))    {
        menge.y = x;                                 /* Anzahl Ministranten */
        break;
    }
  }
  
    /**
     * Beschriftet einzelne Felderrechtecke
     */
  /*========================================================================*/
  public void setText(String TextFelder[][], 
		              Color Backcolor[][],
		              Point Element)
                                     throws Exception     {
  /*========================================================================*/
    Point Rect = new Point(TextFelder.length, TextFelder[0].length);
        
    if (((TextFelder.length != Backcolor.length))         || 
        ((TextFelder[0].length != Backcolor[0].length)))
      throw new Exception();
                                       /* Überprüfen, ob Daten korrekt sind */
    if (Element.x > menge.x)
      return;
    else if(Element.y > menge.y)
      return;
    if (Element.x + Rect.x > menge.x)
      Rect.x = menge.x - Element.x;
    if (Element.y + Rect.y > menge.y)
      Rect.y = menge.y - Element.y;
        
                                                     /* Strings übernehmen  */
    for (int x = Element.x; x < Element.x + Rect.x &&
                            x < menge.x; x++)
      for (int y = Element.y; y < Element.y + Rect.y &&
                              y < menge.y; y++)
        u_textfelder[x][y] = TextFelder[x - Element.x][y - Element.y];
                                                     /* Farben übernehmen   */
    for (int x = Element.x; x < Element.x + Rect.x &&
                            x < menge.x; x++)
      for (int y = Element.y; y < Element.y + Rect.y &&
                              y < menge.y; y++)
        u_backcolorfelder[x][y] = Backcolor[x - Element.x][y - Element.y];
  }
  
    /**
     * Beschriftet die Mitzaehllabels
     */
  /*========================================================================*/
    public void setText(String Text[], 
    		            Color Backcolor[], 
    		            Point Element) {
  /*========================================================================*/
    if (Element.x >= 0) {                            /* Mitzählen oben      */
      int rectx = Text.length;
                                                     /* Strings übernehmen  */
      for (int x = Element.x; x < Element.x + rectx && x < menge.x; x++)
        u_textupzaehl[x] = Text[x - Element.x];
                                                     /* Farbe übernehmen    */
      for (int x = Element.x; x < Element.x + rectx && x < menge.x; x++)
        u_backcolorupzaehl[x] = Backcolor[x - Element.x];
    }
                                                     /* Mitzählen links     */
    else if (Element.y >= 0) {
      int recty = Text.length;
                                              /* Strings & Farbe übernehmen */
      for (int y = Element.y; y < Element.y + recty && y < menge.y; y++)  {
        u_textleftzaehl[y] = Text[y - Element.y];
        u_backcolorleftzaehl[y] = Backcolor[y - Element.y];
      }
    }
  }
  
    /**
     * für Rechteck links oben.
     *  Text-Aufbereitung so dass der Text in der
     *  "MultiLineHeaderRenderer" interpretiert werden kann.
     */
  /*========================================================================*/
    public void setTextRect(String Text)    {
  /*========================================================================*/
    	                    /* Messe-Zeit + lineSeparator + Ministrantenname*/
    String text1, text2;
    int indx = 0;
    indx = Text.indexOf(lineSeparator);
    if (indx >= 0)        {
      text1 = Text.substring(0, indx);
      indx = indx + lineSeparator.length();
      text2 = Text.substring(indx);
      Text = text1 + lineSeparator+ text2;
    }
    else
      Text = Text + lineSeparator;

    textColumn0 = Text;

    if (tableColumn0 != null)  {
       tableColumn0.setHeaderValue(Text);
 /*                                     nur für "Graphics"-Test 
      int w = tableColumn0.getWidth();        // 200
      String  ee =tableColumn0.toString();
      Rectangle rect = panel.getBounds();
      Graphics g = panel.getGraphics();
      g.setFont(new Font(schriftart, Font.PLAIN, schriftgroesse));
      g.setColor(Color.BLUE);
      FontMetrics fm = g.getFontMetrics();
      int slen = fm.stringWidth(Text);
      int basisXline = panel.getInsets().left;  // Text-Koordinaten x,y // 
      int basisYline = panel.getInsets().top;
      int x1 = panel.getLocation().x;
      int x1X = panel.getLocation().x + panel.getX();
      int y1 = panel.getLocation().y;
      int y1Y = panel.getLocation().y + panel.getY();
      int xx = 0; 
      g.clearRect(rect.x + 10,             // x
                   rect.y + 10,                 // y
                   slen,                        // width
                   30);                         // height
      g.drawString(Text,                    // Text
                   rect.x + 10,                 // x     basisXline,* 
                   rect.y + 20);                // y     basisYline *

      tableColumn0.setHeaderValue(textColumn0);
 */
    }
  }

  /*========================================================================*/    
    public void setHorizontalLines(Color LineColor[])    {
  /*========================================================================*/
    for (int y = 0; y < u_hlinecolor.length && y < LineColor.length && y < menge.y; y++)
      u_hlinecolor[y] = LineColor[y];
  }
    
  /*========================================================================*/
    public void setVerticalLines(Color LineColor[])    {
  /*========================================================================*/
    for (int x = 0; x < u_vlinecolor.length && x < LineColor.length && x < menge.x; x++)
      u_vlinecolor[x] = LineColor[x];
  }
    
  /*========================================================================*/
  public Color[] getHorizontalLines()    {
  /*========================================================================*/
    return u_hlinecolor;
  }
  
  /*========================================================================*/
  public Color[] getVerticalLines()    {
  /*========================================================================*/
    return u_vlinecolor;
  }
  
  /*========================================================================*/
  public Color[][] getBackColorFelder()    {
  /*========================================================================*/
    return u_backcolorfelder;
  }

    /**
     * Ausdruck (als Graphics-Bild). Diese Druckausgabe ist mit dem alten
     * JDK 1.1 System gemacht und ist nicht portable.
     * Dieser Ausdruck hat nur eine historische Bedeutung.
     */
  /*========================================================================*/
    public void print(Graphics pgra, Rectangle felder)    {
  /*========================================================================*/

                                     /* Änderung aller Daten in java-Format */
    Point p_labelsize = new Point(u_labelsize.x,u_labelsize.y);
    Point p_labeldiff = new Point(u_labeldiff.x,u_labeldiff.y);
    String p_textleft[] = new String[menge.y];
    Color p_hlinecolor[] = new Color[menge.y];
    for (int y = 0; y < p_textleft.length; y++)        {
      p_textleft[y] = new String(u_textleft[y]);
      p_hlinecolor[y] = new Color(u_hlinecolor[y].getRed(),u_hlinecolor[y].getGreen(), u_hlinecolor[y].getBlue());
    }
    String p_textup[] = new String[menge.x];
    String p_textup2[] = new String[menge.x];
    Color p_vlinecolor[] = new Color[menge.x];
    for (int x = 0; x < p_textup.length; x++)    {
      p_textup[x] = new String(u_textup[x]);
      p_textup2[x] = new String(u_textup2[x]);
      p_vlinecolor[x] = new Color(u_vlinecolor[x].getRed(),u_vlinecolor[x].getGreen(), u_vlinecolor[x].getBlue());
    }
    String p_textfelder[][] = new String[menge.x][menge.y];
    Color p_backcolorfelder[][] = new Color[menge.x][menge.y];
    for (int x = 0; x < p_textfelder.length; x++)
      for (int y = 0; y < p_textfelder[x].length; y++)    {
        p_textfelder[x][y] = new String(u_textfelder[x][y]);
        p_backcolorfelder[x][y] = new Color(u_backcolorfelder[x][y].getRed(),u_backcolorfelder[x][y].getGreen(),u_backcolorfelder[x][y].getBlue());
      }
                   /* folgende werden gleich angepasst,
                   * damit Platz für Namen bzw. Datum gleich wegfallen kann */
    int p_upheight[] = new int[3];
    int p_leftwidth[] = new int[2];
    if (felder.y == 0)    {
      p_upheight[0] = u_upheight[0];
      p_upheight[1] = u_upheight[1];
      p_upheight[2] = u_upheight[2];
    }
    else {
      p_upheight[0] = 0;
      p_upheight[1] = 0;
      p_upheight[2] = 0;
    }
    
    if (felder.x == 0)    {
      p_leftwidth[0] = u_leftwidth[0];
      p_leftwidth[1] = u_leftwidth[1];
    }
    else  {
      p_leftwidth[0] = 0;
      p_leftwidth[1] = 0;
    }
                                  /* benötigt, um Zeilenumbruch zu erzeugen */
    String zeilensp = "";
        
                                 /* Schrift hat andre Maße und ist deshalb
                                  *  nicht-trivial überzusetzen             */
    int i = (tableFont.getSize() / 3) * 2;
                               /* 2*größe ist willkürliche Sperre nach oben */
    for (int x = i; x < 2 * i; x++)  { 
      pgra.setFont(new Font(new String(tableFont.getFontName()), Font.PLAIN, x));
      int f1 = pgra.getFontMetrics().getHeight();
      int f2 = getFontMetrics(tableFont).getHeight();
      if (f1 > f2)    {
        pgra.setFont(new Font(new String(tableFont.getFontName()), Font.PLAIN, (x / 3) * 2));
        break;
      }
    }
    int p_fontascent = pgra.getFontMetrics().getAscent();
        
                          /* Malen entspricht im Folgenden etwa drawTextAll 
                           * nicht unbedingt gleich foreColor
                           * (wie es in drawTextAll ist)                      */
    pgra.setColor(Color.black);  
    if (felder.x == 0) {      /* nur, wenn auch die erste Messe gemalt wird */
                                              /* Texte in Labels ganz links */
      for (int y = 0; y < menge.y && y < felder.height; y++)            {
        Rectangle rectl1 = new Rectangle (DRUCK_RAND_LINKS + 0,    
                                          DRUCK_RAND_OBEN + p_upheight[0] + p_labeldiff.y + (p_labelsize.y + p_labeldiff.y) * y ,
                                          p_leftwidth[1], 
                                          p_labelsize.y);
                                                     /* Ministrantenname    */
        String stringl1 = new String(p_textleft[y + felder.y]);
        Point pointl1 = new Point(DRUCK_RAND_LINKS + 0,
                                  DRUCK_RAND_OBEN + p_upheight[0] + p_labeldiff.y + (p_labelsize.y + p_labeldiff.y) * y + p_fontascent);

        pgra.setClip(rectl1);
        pgra.drawString(stringl1, pointl1.x, pointl1.y);
      }
    }
    if (felder.y == 0) {    /* nur, wenn auch der erste Name angezeigt wird */
                                                     /* Texte in Labels oben*/
      for (int x = 0; x < menge.x && x < felder.width; x++)    {
        Rectangle rectl2 = new Rectangle (DRUCK_RAND_LINKS + p_leftwidth[0] + p_labeldiff.x + (p_labelsize.x + p_labeldiff.x) * x,
                                          DRUCK_RAND_OBEN + 0,
                                          p_labelsize.x , 
                                          p_upheight[1] + p_fontascent);
                     /* Text Messe-Überschrift z.B. "2\r\n\Fr\r\n\18:\r\n00"*/
        String stringl2 = new String(p_textup[x + felder.x]);
        pgra.setClip(rectl2);
        zeilensp = stringl2;
                                         /* kompliziert wegen Zeilenumbruch */
                                 /* umbruch < 10 nur aus Sicherheitsgründen */
        for (int umbruch = 0; umbruch < 10; umbruch++) { 
                    /* Text Messe-Überschrift z.B. "2\r\n\Fr\r\n\18:\r\n00"
                     *  wird in 4 Zeilen ausgegeben                         */
          int indx = zeilensp.indexOf(lineSeparator);
          if (indx >= 0)    {
            String stringl3 = zeilensp.substring(0,indx);
            Point pointl3 = new Point (DRUCK_RAND_LINKS + p_leftwidth[0] + p_labeldiff.x + (p_labelsize.x + p_labeldiff.x) * x, 
                                       DRUCK_RAND_OBEN + (p_fontascent * 2) + pgra.getFontMetrics().getHeight() * umbruch);
            pgra.drawString(stringl3, pointl3.x, pointl3.y);
            zeilensp = zeilensp.substring(indx + lineSeparator.length());
          }
          else    {
            Point pointl4 = new Point(DRUCK_RAND_LINKS + p_leftwidth[0] + p_labeldiff.x + (p_labelsize.x + p_labeldiff.x) * x,
                                      DRUCK_RAND_OBEN + (p_fontascent * 2) + pgra.getFontMetrics().getHeight() * umbruch);
            pgra.drawString(zeilensp, pointl4.x, pointl4.y);
            break;
          }
        }
                                     /* Text Messe-Überschrift z.B. "4\rW2" */
        Rectangle rectl5 = new Rectangle (DRUCK_RAND_LINKS + p_leftwidth[0] + p_labeldiff.x + (p_labelsize.x + p_labeldiff.x) * x, 
                                          DRUCK_RAND_OBEN + p_upheight[1] + p_labeldiff.y ,
                                          p_labelsize.x, 
                                          p_upheight[2]);
        String stringl5 = new String(p_textup2[x + felder.x]);
        pgra.setClip(rectl5);
        zeilensp = stringl5;
                                 /* umbruch < 10 nur aus Sicherheitsgründen */
        for (int umbruch = 0; umbruch < 10 ; umbruch++)    {
                                        /* Text Messe-Überschrift z.B. "4\rW2"
                                         *  wird in 2 Zeilen ausgegeben     */
          int indx = zeilensp.indexOf(lineSeparator);
          if (indx >= 0 )     {
            String stringl6 = zeilensp.substring(0, indx);
            Point pointl6 = new Point(DRUCK_RAND_LINKS + p_leftwidth[0] + p_labeldiff.x + (p_labelsize.x + p_labeldiff.x) * x,
                                      DRUCK_RAND_OBEN + p_upheight[1] + p_labeldiff.y + p_fontascent + pgra.getFontMetrics().getHeight() * umbruch);
            pgra.drawString(stringl6, pointl6.x, pointl6.y);
            zeilensp = zeilensp.substring(indx + lineSeparator.length());
          }
          else    {
            Point pointl7 = new Point(DRUCK_RAND_LINKS + p_leftwidth[0] + p_labeldiff.x + (p_labelsize.x + p_labeldiff.x) * x, 
                                      DRUCK_RAND_OBEN + p_upheight[1] + p_labeldiff.y + p_fontascent + pgra.getFontMetrics().getHeight() * umbruch);
            pgra.drawString(zeilensp, pointl7.x, pointl7.y);
            break;
          }
        }
      }
    }
        
                                  /* keine Mitzaehllabels, aber Platz dafür */
                                          /* Texte und Farben in den Labels */
    for (int x = 0; x < menge.x && x < felder.width; x++)
      for (int y = 0; y < menge.y && y < felder.height; y++) {
        pgra.setColor(p_backcolorfelder[x + felder.x][y + felder.y]);
        Rectangle rectl8 = new Rectangle (DRUCK_RAND_LINKS + p_leftwidth[0] + p_labeldiff.x + (p_labelsize.x + p_labeldiff.x) * x , 
                                          DRUCK_RAND_OBEN + p_upheight[0] + p_labeldiff.y + (p_labelsize.y + p_labeldiff.y) * y, 
                                          p_labelsize.x, 
                                          p_labelsize.y);
        pgra.setClip(rectl8);
        pgra.fillRect(DRUCK_RAND_LINKS + p_leftwidth[0] + p_labeldiff.x + (p_labelsize.x + p_labeldiff.x) * x , 
                      DRUCK_RAND_OBEN + p_upheight[0] + p_labeldiff.y + (p_labelsize.y + p_labeldiff.y) * y, 
                      p_labelsize.x,
                      p_labelsize.y);
                                        /* entspricht nicht unbedingt ForeColor
                                         *  (wie bei drawTextAll)           */
        pgra.setColor(java.awt.Color.black);
        String stringl8 = p_textfelder[x + felder.x][y + felder.y];
        Point pointl8 = new Point(DRUCK_RAND_LINKS + p_leftwidth[0] + p_labeldiff.x + (p_labelsize.x + p_labeldiff.x) * x , 
                                  DRUCK_RAND_OBEN + p_upheight[0] + p_labeldiff.y + (p_labelsize.y + p_labeldiff.y) * y + p_fontascent);
        pgra.drawString(stringl8, pointl8.x, pointl8.y);
      }
                              /* Clipping region auf ganze Fläche ausdehnen */
    pgra.setClip(DRUCK_RAND_LINKS + 0,
                 DRUCK_RAND_OBEN + 0,
                 p_leftwidth[0] + (p_labelsize.x + p_labeldiff.x) * felder.width, 
                 p_upheight[0] + (p_labelsize.y + p_labeldiff.y) * felder.height);
                                  /* Folgendes entspricht drawVerticalLines */
    for (int x = 0; x < menge.x && x < felder.width ; x++)    {
      pgra.setColor(p_vlinecolor[x + felder.x]);
      pgra.fillRect(DRUCK_RAND_LINKS + p_leftwidth[0] + (p_labeldiff.x + p_labelsize.x) * x,
                    DRUCK_RAND_OBEN + 0,
                    p_labeldiff.x,  
                    p_upheight[0] + (p_labelsize.y + p_labeldiff.y) * felder.height);
    }
        
                                                 /* und drawHorizontalLines */
    for (int y = 0; y  < menge.y && y < felder.height; y++)    {
      pgra.setColor(p_hlinecolor[y + felder.y]);
      pgra.fillRect(DRUCK_RAND_LINKS + 0, 
                    DRUCK_RAND_OBEN + p_upheight[0] + (p_labeldiff.y + p_labelsize.y) * y, 
                    p_leftwidth[0] + (p_labelsize.x + p_labeldiff.x) * felder.width, 
                    p_labeldiff.y);
    }
  }
    /**
     * Ausdruck (als Liste). Diese Druckausgabe ist mit dem
     * JDK 1.2 System als einfache Liste gemacht.
     */
  /*========================================================================*/
    public void printPage(String liste, String title)    {
  /*========================================================================*/
    boolean messezeile = false;
    String line = null;                 /* Druckzeile                       */
    String lineBlank = new String ("                                       ");
    Vector lineVector = new Vector();
    
    
                                  /* benötigt, um Zeilenumbruch zu erzeugen */
    String zeilensp = liste + lineSeparator;
    int messennr = 0;                                /* Anzahl Messen       */
    int z;
    while ((z = zeilensp.indexOf(lineSeparator)) > 1) {
      line = zeilensp.substring(0, zeilensp.indexOf(lineSeparator));
      String linet1 = "";
      String lineth = "";
      String linet2 = "";
      String linet3 = "";
      int t1 = line.indexOf("\t");
      if (t1 > 0)
         messezeile = true;                          /* Zeile mit  Messe    */
      else
         messezeile = false;                         /* Zeile mit Weihrauch */ 
      if ((t1 >= 0)   &&
          (t1 < TAB1))  {
        messennr++; 
        linet1 = line.substring(0, t1) + lineBlank.substring(0, (TAB1 - t1));
        lineth = line.substring(t1 + 1);
        int t2 = lineth.indexOf("\t");
        if ((t2 >= 0)   &&
            (t2 < TAB2)){
          linet2 = lineth.substring(0, t2) + lineBlank.substring(0, (TAB2 - t2));
          linet3 = lineth.substring(t2 + 1);
        }
        else
          linet3 = lineth;
        line = linet1 + linet2 + linet3;
      }
      if (messezeile)                                /* neue Messe          */
        lineVector.addElement(lineBlank);

      if ((line.length() > MAXLINE)      &&          /* Zeile zu lang       */
          (line.indexOf(linelim) >= 0)) {            /* Zeile mit ","       */
        String linet = new String ("");
        StringTokenizer linetoc =  new StringTokenizer (line, linelim , true);
         while (linetoc.hasMoreTokens()) {
          String linetoch = new String (linetoc.nextToken());
          if ((linet.length() > 0)  &&
             ((linet.length() + linetoch.length()) > MAXLINE)) {
            lineVector.addElement(linet);
            int blalen = 2;
                                      /* falls Schriftart nicht "Monospaced"
                                       *  sind Blank kleiner                */
            if (schriftart.equals("Monospaced"))
              blalen = 1;
            linet = lineBlank.substring(0, TAB1 + (TAB2 * blalen)); 
            linet = linet + linetoch;
          }
          else
            linet = linet + linetoch;
        }
        if (linet.length() > 0)
          lineVector.addElement(linet);
      }
      else
        lineVector.addElement(line);
      zeilensp = zeilensp.substring(z + lineSeparator.length());
    }
    
    ListePrinter sfp = new ListePrinter(lineVector, title);
    if (sfp.setupPageFormat()) {                /* Druckseitenkonfiguration */
      if (sfp.setupJobOptions()) {              /* Jobkonfiguration         */
        try {
          sfp.printListe();
        }
        catch (Exception fehler) {
          JOptionPane.showMessageDialog(this,
          "Beim Drucken ist ein Fehler aufgetreten." + lineSeparator + 
          "Fehler:" + lineSeparator + 
          fehler.toString(), 
          "Fehler",
          JOptionPane.ERROR_MESSAGE);
        }
      }
    }
  }
    /**
     * 
     * @param eventPoint Koordinaten beim Klick
     * @return ClickTable mit CellTable: x = columnIndex
     *                                   y = RowIndex 
     */
  /*======================================================================*/
  public ClickTable getClickTable(Point eventPoint) {
  /*======================================================================*/
      int eventx;                       /* x-Koordinaten beim Klick         */
      int eventy;                       /* y-Koordinaten beim Klick         */
      int rectx;                        /* Rectangle x                      */
      int recty;                        /* Rectangle y                      */
      int rectw;                        /* Rectangle x + Breite             */
      int recth;                        /* Rectangle y + Höhe               */
      int session;                      /* Table Session Nr.                */
      Point retPoint = null;            /* Return Zelle(x,y)                */
      ClickTable clickTable = null;
      
      eventx = eventPoint.x;                    /* x-Koordinaten beim Klick */
      eventy = eventPoint.y;                    /* y-Koordinaten beim Klick */
      if ((eventx < 0)    ||
          (eventy < 0))
        return (null);
      Enumeration el = koordinaten.elements();
      while (el.hasMoreElements()) {
        CellTable cl = (CellTable)el.nextElement();
        session = cl.session;                        /* Table Session Nr.   */
        if (session != tableSession)
          continue;                              /* Table Session Nr.falsch */
        rectx = cl.rect.x;                           /* Rectangle x         */
        recty = cl.rect.y;                           /* Rectangle y         */
        rectw = rectx + cl.rect.width;               /* Rectangle x + Breite*/
        recth = recty + cl.rect.height;              /* Rectangle y + Höhe  */
        if ((eventx >= rectx)      &&
            (eventx    <= rectw)      &&
            (eventy >= recty)      &&
            (eventy <= recth)) {
          retPoint = new Point(cl.columnIndex, cl.rowIndex);
          clickTable = cl.clickTable;
          clickTable.clickPoint = retPoint;
          return (clickTable);
        }
        
      }
      return clickTable;
    }
 
   /**
    * Spalten-Überschrift mit Daten füllen
    * @param cm
    */
  /*========================================================================*/
  public void setMesseColumn(DefaultTableColumnModel cm) {
  /*========================================================================*/
    int breit, ind = 0;
    String title = null;
    
    for (int i = 0; i < (menge.x + MinieSize.FIRST_COLUMN_MESSE); ++i) {
      if (i == 0)
        breit = namensfeldbreite;              /* Spalte 0 mit Namensbreite */
      else if (i == 1)
          breit = messenfeldbreite;           /* Spalte 1                  */
      else 
        breit = feldbreite;                    /* Spalte 2,3,.. Feldbreite  */ 
      TableColumn col = new TableColumn(i, breit);
      {
      if (i == 0)
        tableColumn0 = col;
      }
      if (i == 0)
        title = linebla + lineSeparator + linebla + lineSeparator + "Ministrantenname" + lineSeparator + linebla + lineSeparator + textColumn0;
      else if (i == 1)
        title =  " " + lineSeparator + "Anzahl" + lineSeparator + "Messen" + lineSeparator + "für"  + lineSeparator + "Ministrant";
      else if (i >= MinieSize.FIRST_COLUMN_MESSE) {
        ind = i - MinieSize.FIRST_COLUMN_MESSE;      /* Index für Messe     */
        title = new String (u_textup[ind]) + lineSeparator +
                new String(u_textup2[ind]) + lineSeparator +
                new String(u_textupzaehl[ind]);
      }
      else
        title = "Fehler";
      col.setHeaderValue(title);
      col.setMinWidth(18);
      cm.addColumn(col);
    }
  }
   
  /*========================================================================*/
  public void showLabel(boolean dia) {
  /*========================================================================*/
    this.dia = dia;
    panel.setBackground(Color.lightGray);
    if (dia == true)
      tableSession = 1;                             /* Table Session fest   */
    else {                                           /* Hauptfenster        */
      tableSessionLfdNr++;                           /* neue Table Session  */
      tableSession = tableSessionLfdNr;
    }
                                                  /* Spaltenmodell erzeugen */
    DefaultTableColumnModel cm = new DefaultTableColumnModel();
    cm.setColumnMargin(breiteabstand);                /* aus Breite-Abstand */
    setMesseColumn(cm);                      /* Messe als Überschrift holen */
 
                       /*Tabelle mit Farben erzeugen und ContentPane füllen */
    if (table == null) {                        /* table noch nicht erzeugt */
      TableModel tm = new MyTableModel();            /* Table Model         */
      table = new JTable(tm);
      if (dia == false) {                            /* Hauptfenster        */
        panel.add(new JLabel("          Auswahl   Ministranten   für   Messen:" +
                 "   (Auswahl --> linke Maus,   Sperre -->rechte Maus)"),
                             BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        miniplaner.timer_timer(true);              /* Autosave starten    */
      }
      else                                           /* Ansicht             */
        panel.add(table);
    }
    table.setColumnModel(cm);
    Font tableFont = new Font(schriftart, Font.PLAIN, schriftgroesse);
    table.setFont(tableFont);                        /* aus Schriftgröße    */
    table.setRowHeight(feldhoehe);                   /* aus Feldhöhe        */
    table.setRowMargin(hoeheabstand);                /* aus Höhe-Abstand    */
    table.setGridColor(Color.red);
    table.addRowSelectionInterval(0, (menge.y - 1));
                         /* MultiLineHeader (d.h. "lineSeparator" vorhanden)*/
    TableCellRenderer renderer = new MultiLineHeaderRenderer();
    TableColumnModel model = table.getColumnModel();
    for (int j = 0; j < model.getColumnCount(); j++) {
      model.getColumn(j).setHeaderRenderer(renderer);
    }
                                             /* Zellen mit Farben versorgen */
    table.setDefaultRenderer(Object.class, new ColoredTableCellRenderer());
    table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
    table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    table.addMouseListener(this);
    table.addMouseMotionListener(this);
                                                     /* JTableHeader holen  */
                              /* spalten nicht resizable machen, 
                               * nicht zulassen dass die Spaltenreihenfolge
                               *  geändert werden kann                      */
    JTableHeader header = table.getTableHeader();
    header.setResizingAllowed(false);
    header.setReorderingAllowed(false);
                                                     /* Selection Handler   */ 
//  ListSelectionModel listSelectionModel = table.getSelectionModel();
//  listSelectionModel.addListSelectionListener(new ListSelectionHandlerRow());
//  ListSelectionModel listSelectionColumnModel = table.getColumnModel().getSelectionModel();
//  listSelectionColumnModel.addListSelectionListener(new ListSelectionHandlerColumn());

  }
  
   /**
    * Tabellenmodell erzeugen (Inhalt Tabelle)
    */
  /*------------------------------------------------------------------------*/
  class MyTableModel extends AbstractTableModel {
  /*------------------------------------------------------------------------*/
    private static final long serialVersionUID = 1L;
    /**
     * Anzahl Ministranten (Reihe)
     */
    /*======================================================================*/
    public int getRowCount()  {
    /*======================================================================*/
      return menge.y;   
    }
    
    /**
     * Anzahl Messen (Spalten) + ertste 2 Spalten
     */
    /*======================================================================*/
    public int getColumnCount()   {
    /*======================================================================*/
      return (menge.x + MinieSize.FIRST_COLUMN_MESSE);
    }
    
    /**
     * Versorgung der Zellen (beim Laden und durch Eingabe)
     * Anforderung vom "table". 
     * In der CellTable sind Koordinaten un Click gespeichert, desshalb
     * müssen die Koordinaten innerhalb einer Table Session unverändert bleiben
     * return wird am Oberfläche angezeigt.
     * (Die Speicherung der Koordinaten stellt eine reine Java Übung dar !!)
     */
    /*======================================================================*/
    public Object getValueAt(int row, int column)  {
    /*======================================================================*/
      Rectangle rect = table.getCellRect( row, column, true );
  /*
      if ((column != 0)            &&
          (column != 1)) 
        System.out.println("getValueAt(" + row + "," + column + ")=" +
        "Rectangle width(x)*height(y)="+ rect.width + " * " + rect.height + " Point=(" + rect.x + "," + rect.y + ")");
//      for (int i = 0; i < 10000000; i++);
  */            

      String key = "[" + row + linelim + column + linelim + tableSession + "]";
      if (!koordinaten.containsKey(key)) {       /* Eintrag nicht vorhanden */
        CellTable cell = new CellTable(row, column, rect, tableSession);
        koordinaten.put(key, cell);              /* Eintrag neu             */
        String key0 = "[" + row + linelim + column + linelim + (tableSession - 1) + "]";
        if (koordinaten.containsKey(key0))       /* alter Eintrag vorhanden */
          koordinaten.remove(key0);              /* alter Eintrag löschen   */
      }

      String value = null;
      if (column == 0)
        value = new String (u_textleft[row]);      /* Ministrantenname      */
      else if (column == 1)
        value = new String (u_textleftzaehl[row]);
      else
        value = new String (u_textfelder[column - MinieSize.FIRST_COLUMN_MESSE][row]);
      return value;
    }
    
    /**
     * Zelle Editable wenn Ministrant ministrieren kann
     */
    /*======================================================================*/
    public boolean isCellEditable(int rowIndex, int columnIndex)     {
    /*======================================================================*/
      return (false);                  /* z.Z. keine Text-Eingabe gewünscht */
    }
  }
    /**
    * Farbe vergeben
    */
  /*------------------------------------------------------------------------*/
  public class ColoredTableCellRenderer implements TableCellRenderer {
  /*------------------------------------------------------------------------*/
//    private Color lightBlue = new Color(160, 160, 255);
//    private Color darkBlue  = new Color( 64,  64, 128);
    
    /*======================================================================*/
    public Component getTableCellRendererComponent(JTable table,
                                                   Object value,
                                                   boolean isSelected,
                                                   boolean hasFocus,
                                                   int row,
                                                   int column)  {
    /*======================================================================*/
/*
      Rectangle rect = table.getCellRect(table.getSelectedRow(), table.getSelectedColumn(), true );
      if ((isSelected == true)            &&
          (hasFocus == true)) 
         System.out.println("CellRendererComponent(" + row + "," + column + ")=" +
          "getLeadSelection: " + 
                       table.getSelectionModel().getLeadSelectionIndex() + "," +
                     table.getColumnModel().getSelectionModel().getLeadSelectionIndex() + ")" +
                     "Rectangle width(x)*height(y)="+ rect.width + " * " + rect.height + " Point=(" + rect.x + "," + rect.y + ")" +
                     " selected, fokus(" + isSelected + "," + hasFocus+ ")");
*/   
                                                     /* Table Zelle         */
//      int rowIndex = table.getSelectionModel().getLeadSelectionIndex();
//      int columnIndex = table.getColumnModel().getSelectionModel().getLeadSelectionIndex();

      JLabel label = new JLabel((String)value);
      label.setOpaque(true);
      Border b = BorderFactory.createEmptyBorder(1, 1, 1, 1);
      label.setBorder(b);
      label.setFont(table.getFont());
      label.setForeground(table.getForeground());
      label.setBackground(table.getBackground());
      label.setHorizontalAlignment(SwingConstants.CENTER);
      label.setVerticalAlignment(SwingConstants.CENTER);

                                                     /* Java neue Logik     */
      if (column == 0)
         label.setBackground(Color.yellow);
      else if (column == 1)                          /* Spalte Messen-Zähler*/
        label.setBackground(u_backcolorleftzaehl[row]);
      else if (column >= MinieSize.FIRST_COLUMN_MESSE)
        label.setBackground(u_backcolorfelder[column - MinieSize.FIRST_COLUMN_MESSE][row]);
      if (row == mouseRow || column == mouseColumn)
        label.setBorder(BorderFactory.createLineBorder(new Color(0, 0, 160), 1));
 
      return label;
    }
 
  }
  
  /**
   * MultiLineHeader (d.h. "lineSeparator" vorhanden)
   */
  /*------------------------------------------------------------------------*/
  public class MultiLineHeaderRenderer extends JList implements TableCellRenderer {
  /*------------------------------------------------------------------------*/
    private static final long serialVersionUID = 1L;
    
    /*======================================================================*/
    public MultiLineHeaderRenderer() {
    /*======================================================================*/
      setOpaque(true);
      setBackground(Color.cyan);
      setForeground(Color.black);
      setBorder(UIManager.getBorder("TableHeader.cellBorder"));
      ListCellRenderer renderer = getCellRenderer();
      ((JLabel) renderer).setHorizontalAlignment(JLabel.CENTER);
      setCellRenderer(renderer);
    }
    
    /*======================================================================*/
    public Component getTableCellRendererComponent(JTable table, Object value,
                 boolean isSelected, boolean hasFocus, int row, int column) {
    /*======================================================================*/
 /*
    System.out.println("MultiLineHeaderRenderer getTableCellRendererComponent(" + row + "," + column + ")=" + value +
                     " isSelected=" + isSelected + " hasFocus=" + hasFocus);
*/
      setFont(table.getFont());
      String str = (value == null) ? "" : value.toString();
      BufferedReader br = new BufferedReader(new StringReader(str));
      String line = null;
      Vector v = new Vector();
      try {
        while ((line = br.readLine()) != null) {
          v.addElement(line);
        }
      }
      catch (IOException fehler) {
    	JOptionPane.showMessageDialog(this,
            "Fehler beim Bilden einer mehrzeiligen Überschrift : " + line  + lineSeparator + 
            fehler.toString(), 
            "Fehler",
            JOptionPane.ERROR_MESSAGE);
      }
      setListData(v);
                                          /* Die Spalte vom Header "Messe"
                                           *  bekommt die vorgegebene Farbe */
      if (column == 0) {
        if (activeMesseColumn >= 0 &&
            activeMesseColumn < u_backcolorupzaehl.length)
          setBackground(u_backcolorupzaehl[activeMesseColumn]);
        else
          setBackground(Color.yellow);
      }
      else if (column >= MinieSize.FIRST_COLUMN_MESSE)
        setBackground(u_backcolorupzaehl[column - MinieSize.FIRST_COLUMN_MESSE]); 

      return this;
    }
  }
  /**
   * "mouseClicked" wird nach
   * - "ListSelectionHandlerColumn" und
   * - "ListSelectionHandlerRow"     aufgerufen.
   * @Override
   */
  /*======================================================================*/
  public void mouseClicked(MouseEvent event) {
  /*======================================================================*/
    if ((dia)           ||                           /* Ausgabe als Dialog*/
        (menge.x < 1))                               /* keine Spalte Messe*/
      return;

    Point point = event.getPoint();
    int mouseRow = table.rowAtPoint(point);
    int mouseColumn = table.columnAtPoint(point);
//  System.out.println(" mouseClicked() (row, column): ("  + mouseRow + "," + mouseColumn + ")");
    Point mousePoint = new Point(mouseColumn, mouseRow);
    boolean locked = false;                          /* Click nicht gesperrt*/
    ClickTable clickTable = getClickTable(event.getPoint());
    if (clickTable == null)
      return;                              /* showLabel() neu aufgerufen    */
    Point retPoint = clickTable.clickPoint;
    if (retPoint == null) 
      return;
    if (!mousePoint.equals(retPoint))     /* Rechnung der Koordinaten falsch*/
       return;

    int button = event.getButton();
    locked = clickTable.isLocked(button);            /* MouseButton gesperrt*/
 

    if (((button == MouseEvent.BUTTON1)   ||         /* MouseButton.LEFT    */
        ((button == MouseEvent.BUTTON3))    &&       /* MouseButton.RIGHT   */
         (locked == false))) {
      int column = retPoint.x;
      if (column >= MinieSize.FIRST_COLUMN_MESSE) {
        int row = retPoint.y;
        Point retPointMesse = new Point((column - MinieSize.FIRST_COLUMN_MESSE) , row);
        activeMesseColumn = retPointMesse.x;
        miniplaner.BigL_mouseDown(retPointMesse, 0);      /* Auswahl Ministrant  */
        miniplaner.BigL_mouseMove(retPointMesse, 0);      /* Auswahl Ministrant  */
        miniplaner.BigL_mouseUp(retPointMesse, button);   /* Click Bearbeitung   */
        miniplaner.timer_timer(true);                     /* Autosave starten    */
        table.getTableHeader().repaint();
        clickTable.setTime(button);                  /* MouseButton sperren */
//        System.out.println(" mouseClicked getClickTable=(" + retPoint.x + "," + retPoint.y + ") Button=" + button);
      }
    }
  }
  
  /**
   * @Override
   */
  /*======================================================================*/
  public void mouseEntered(MouseEvent event) {
  /*======================================================================*/
    //    System.out.println("mouseEntered : " + event.toString());
  }

  /*======================================================================*/
  public void mouseMoved(MouseEvent event) {
  /*======================================================================*/
    int row = table.rowAtPoint(event.getPoint());
    int column = table.columnAtPoint(event.getPoint());
    if (row != mouseRow || column != mouseColumn) {
      mouseRow = row;
      mouseColumn = column;
      table.repaint();
      table.getTableHeader().repaint();
    }
  }

  /*======================================================================*/
  public void mouseDragged(MouseEvent event) {
  /*======================================================================*/
    mouseMoved(event);
  }
  /**
   * @Override
   */
  /*======================================================================*/
  public void mouseExited(MouseEvent event) {
  /*======================================================================*/
    mouseRow = -1;
    mouseColumn = -1;
    table.repaint();
    table.getTableHeader().repaint();
  }
  /**
   * @Override
   */
  /*======================================================================*/
  public void mousePressed(MouseEvent event) {
    //    System.out.println("mousePressed : " + event.toString());
  }
  /**
   * @Override
   */
  /*======================================================================*/
  public void mouseReleased(MouseEvent event) {
  /*======================================================================*/
    //    System.out.println("mouseReleased : " + event.toString());
  }
  /**
   * Beim Click wird die Methode "valueChanged" für alle Zelle der Table
   * aufgerufen. Nur der erste Aufruf nach
   *  "ListSelectionHandlerColumn valueChanged()" enthält der richtige Index.
   *  "ListSelectionHandlerRow" wird nach "ListSelectionHandlerColumn"
   * aufgerufen.
   */
  /*------------------------------------------------------------------------*/
//class ListSelectionHandlerRow implements ListSelectionListener {
  /*------------------------------------------------------------------------*/
    /*======================================================================*/
//  public void valueChanged(ListSelectionEvent e) {
       /*======================================================================*/
//    ListSelectionModel lsm = (ListSelectionModel)e.getSource();

//    int firstIndex = e.getFirstIndex();
//    int lastIndex = e.getLastIndex();
                /* "ListSelectionHandlerColumn valueChanged()" aufgerufen ? */
//    if (firstColumnIndex >= 0) {
//      firstColumnIndex = - 1;    
//      clickfrei = true;                            /* MouseEvent entsperren*/
//      System.out.println(" ListSelection valueChanged Column,row=(" + firstColumnIndex + "," + firstIndex + ")");
//    }
//  }
//}
  /**
   * Beim Click wird die Methode "valueChanged" für alle Zelle der Table
   * aufgerufen. Nur der erste Aufruf enthält der richtige Index.
   * "ListSelectionHandlerColumn" wird vor "ListSelectionHandlerRow"
   * aufgerufen.
   */
  /*------------------------------------------------------------------------*/
//class ListSelectionHandlerColumn implements ListSelectionListener {
  /*------------------------------------------------------------------------*/
    /*======================================================================*/
//  public void valueChanged(ListSelectionEvent e) {
    /*======================================================================*/
//    ListSelectionModel lsm = (ListSelectionModel)e.getSource();

//    int firstIndex = e.getFirstIndex();
//    int lastIndex = e.getLastIndex();
//    firstColumnIndex = firstIndex;
//    System.out.println(" ListSelectionHandlerColumn valueChanged Column=(" + firstIndex + "," + lastIndex + ")");
//  }
//}
  
 /**
   * Koordinaten und Click-Zeit einer Zelle der Table (keine Überschrift)
   * ( Die Klasse stellt eine reine Java Übung dar,
   *  für den Ablauf wäre nicht notwendig, da das Ereignis mouseClicked()
   *  die "Column" und "Row" Koordinaten der Tabelle "table" zur Verfügung stellt)
   */
  /*------------------------------------------------------------------------*/
  public class CellTable  {
  /*------------------------------------------------------------------------*/
                                        /* Row (Nr. x Zelle)                */
    private int rowIndex = - 1;
                                        /* Column (Nr. y Zelle)             */
    private int columnIndex = - 1;
                             /* Rectangle enthält Point(x,y) (width ,height)*/
    private Rectangle rect = null;
                                        /* Table Session Nr.                */
    private int session = - 1; 
                                        /* MouseButton Steuerung            */
    private ClickTable clickTable = null;
    
    /*======================================================================*/
    public CellTable(int rowIndex, int columnIndex, 
    		         Rectangle rect, int tableSession) {
    /*======================================================================*/
      this.rowIndex = rowIndex;                 /* Row (Nr. x Zelle)        */
      this.columnIndex = columnIndex;           /* Column (Nr. y Zelle)     */
      this.rect = rect;                         /* Koordinaten mit Größe    */
      this.session = tableSession;              /* Table Session Nr.        */
      this.clickTable = new ClickTable();       /* MouseButton Steuerung    */
    }
  }
  
   /**
   * Koordinaten und Click-Zeit einer Zelle der Table (keine Überschrift)
   * ( Die Klasse stellt eine reine Java Übung dar,
   *  für den Ablauf wäre nicht notwendig, da das Ereignis mouseClicked()
   *  die "Column" und "Row" Koordinaten der Tabelle "table" zur Verfügung stellt)
   *
  /*------------------------------------------------------------------------*/
  public class ClickTable  {
  /*------------------------------------------------------------------------*/
    private int clickButton;       /* letzter Click                         */
    private long clickZeit;        /* Uhrzeit letzetr Click                 */
    private Point clickPoint;      /* Column und Row der Zelle in der Table */
  
    /*======================================================================*/
    public ClickTable() {
    /*======================================================================*/
      this.clickButton = - 1;      /* letzter Click                         */
      this.clickZeit = - 1;        /* Uhrzeit letzetr Click                 */
      this.clickPoint = null;      /* Column und Row der Zelle in der Table */
    }
    /*======================================================================*/
    public void  setTime(int button) {
       /*======================================================================*/
      Date startdate = new Date();          /* aktuelle Uhrzeit             */      
      clickZeit = startdate.getTime();      /* akt. Uhrzeit in Millisekunden*/
      clickButton = button;                 /* letzter Click                */
    }
    /**
     * Sperrzeit für Click 
     * (zur Zeit wird nur beim "MouseButton.RIGHT" verwendet)
     */
    /*======================================================================*/
    public boolean  isLocked(int button) {
       /*======================================================================*/
      boolean ret = false;
      if (clickButton == button) {
        Date aktdate = new Date();          /* aktuelle Uhrzeit             */      
        long aktTime = aktdate.getTime();   /* akt. Uhrzeit in Millisekunden*/ 
        long altzeit = clickZeit + 100;
        if (aktTime > altzeit)
         ret = true;
      }
      return (ret);
    }
  }
  /**
   * Klasse für Ausgabe der Ausgabe der Druckliste.
   */
  /*------------------------------------------------------------------------*/
  public class ListePrinter implements Printable {
  /*------------------------------------------------------------------------*/
    private static final int RESMUL = 4;
    private PrinterJob       pjob;
    private PageFormat       pageformat;
    private PageInfo         pginf;     /* Klasse für Verwaltung der Seiten */
    private String           title;
    private Hashtable        lineTable;       /* Hashtable mit allen Zeilen */
    private int              linePosNr;       /* akt. Eintrag in Hashtable  */

    /*======================================================================*/
    public ListePrinter(Vector lineVector, String title)  {
    /*======================================================================*/
      Enumeration lineVectorEnum;                 /* Enumeration lineVector */
      String line;                                /* Zeile                  */
      int linenr = 0;                             /* Hash Key als Zeile-Nr. */
      
      pjob  = PrinterJob.getPrinterJob();
      this.title = "Miniplan " + title;              /* Miniplan Monat Jahr */
      lineTable  = new Hashtable();
      lineVectorEnum = lineVector.elements();
      while (lineVectorEnum.hasMoreElements()) {     /* Zeile vorhanden     */
        linenr++;                                    /* Zeilennummer        */
        line = (String)lineVectorEnum.nextElement();
        int len = line.length();                     /* Länge Zeile         */
        int lenl = line.lastIndexOf(linelim + linebla);  /* "  " am Ende    */
        int len2 = len - 2;
        if ((len2 > 0)           &&
            (len2 == lenl))
          line = line.substring(0, lenl);       /* ", " am Ende eliminieren */
        lenl = line.lastIndexOf(linelim);            /* "," am Ende         */
        len = len - 1;
        if ((len > 0)           &&
            (len == lenl))
          line = line.substring(0, lenl);        /* "," am Ende eliminieren */
        int len3 = line.indexOf(linebla);
        if (len3 == 0) {                             /* Anfang Zeile " "    */
          lenl = line.indexOf(linelim);              /* "," in der Zeile    */
          int blalen = 2;
                                      /* falls Schriftart nicht "Monospaced"
                                       *  sind Blank kleiner                */
          if (schriftart.equals("Monospaced"))
            blalen = 1;
          int len4 = TAB1 + (TAB2 * blalen);
          if (lenl == len4)
              line = line.substring(0, len4) + line.substring(len4 + 1);
        }
        Integer lineInteger = Integer.valueOf(linenr);
        lineTable.put(lineInteger, line);
      }
    }

    /**
     * Dialog-Abfrage über Druckseitenkonfiguration.
     * @return true falls Dialog mit "OK" beendet.
     */
    /*======================================================================*/
    public boolean setupPageFormat()  {
    /*======================================================================*/
      PageFormat defaultPF = pjob.defaultPage();
                                /* Abfrage am Bildschirm : Seite einrichten */
      pageformat = pjob.pageDialog(defaultPF); 
      pjob.setPrintable(this, this.pageformat);
                       /* true : wenn Dialog mit "OK" beendet (Obj geändert)*/
      return (pageformat != defaultPF);
    }
    
    /**
     * Dialog-Abfrage über Jobkonfiguration. 
     * @return true falls Dialog mit "OK" beendet.
     */ 
    /*======================================================================*/
    public boolean setupJobOptions()  {
    /*======================================================================*/
      return pjob.printDialog();     /* true : wenn Dialog mit "OK" beendet */
    }
    
    /*======================================================================*/
    public void printListe()  throws PrinterException  {
    /*======================================================================*/
      pginf = new PageInfo();                      /* Verwaltung der Seiten */
      linePosNr = 0;                          /* akt. Eintrag in Hashtable  */
      pjob.print();
    }
    /**
     * 
     */
    /*======================================================================*/
    public void setLinePosNr(int nr)  {
    /*======================================================================*/
      linePosNr = nr;                          /* akt. Eintrag in Hashtable  */
    }
    
    /**
     * Nächste Zeile lesen
     * @return <code/> String falls Zeile vorhanden,
     *                        sonst <code/> null
     */
    /*======================================================================*/
    public String readLine()  {
    /*======================================================================*/
      String ret = null;
      linePosNr++;                              /* akt. Eintrag in Hashtable*/
      Integer linePosInteger = Integer.valueOf(linePosNr);
      if (lineTable.containsKey(linePosInteger)) {
        ret = (String)lineTable.get(linePosInteger); /* Zeile gefunden           */
      }
      return (ret);
    }

   /**
    * ---Implementierung von Printable-------------------
    */
    /*======================================================================*/
    public int print(Graphics g, PageFormat pf, int page)
                                 throws PrinterException  {
    /*======================================================================*/
      int ret = PAGE_EXISTS;
      String line = null;
      if (pginf.knownPage(page)) {                /* Page schon gelesen ?   */
        setLinePosNr(pginf.getLineOffset(page));  /* dann rückpositionieren */
        line = readLine();                        /* Zeile lesen            */
      } else {                                    /* Page noch nicht gelesen*/
        int offset = linePosNr;
        line = readLine();                        /* Zeile lesen            */
        if (line == null) {               /* gelesene Zeile */
          ret = NO_SUCH_PAGE;
        } else {
          pginf.createPage(page);          /* Positionieren !! */
          pginf.setLineOffset(page, offset);
        }
      }
      
      if (ret == PAGE_EXISTS) {                      /* PAGE_EXISTS = 0     */
                               /* Seite ausgeben, Grafikkontext vorbereiten */
        Graphics2D g2 = (Graphics2D)g; 
        g2.scale(1.0 / RESMUL, 1.0 / RESMUL);                     
        int ypos = (int)pf.getImageableY()  * RESMUL;
        int xpos = ((int)pf.getImageableX() + 2) * RESMUL;
        int yd = 12 * RESMUL; 
        int ymax = ypos + (int)pf.getImageableHeight() * RESMUL - yd;
                                                     /* Seitentitel ausgeben*/
        ypos += yd; 
        g2.setColor(Color.black);
        g2.setFont(new Font(schriftart, Font.BOLD, schriftgroesse * RESMUL));
                                               /* Überschrift mit Seiten-Nr.*/
        g.drawString(title + ", Seite " + (page + 1), xpos, ypos);
        g.drawLine(xpos, 
                   ypos + 6 * RESMUL, 
                   xpos + (int)pf.getImageableWidth() * RESMUL, 
                   ypos + 6 * RESMUL);                                   
        ypos += 2 * yd;
                                                     /* Zeilen ausgeben     */
        g2.setColor(new Color(0, 0, 127)); 
        g2.setFont(new Font(schriftart, Font.PLAIN, 10 * RESMUL));
        while (line != null) {                   /* einzelne Zeilen ausgeben*/
          g.drawString(line, xpos, ypos);
          ypos += yd;
          if (ypos >= ymax) {                        /* bis Blatt voll      */
            break;
          }
          line = readLine();                         /* Zeile lesen         */
        }
      }
      return ret;
    }
  }
  
  /*------------------------------------------------------------------------*/
  public class PageInfo {
  /*------------------------------------------------------------------------*/
    Vector pageinfo;

    /*======================================================================*/
    public PageInfo()  {
       /*======================================================================*/
      pageinfo = new Vector();
    }

   /**
    *  Seitendefinition und -abfrage
    */
    /*======================================================================*/
    public void createPage(int page)  {
    /*======================================================================*/
      for (int i = pageinfo.size(); i <= page; ++i) {
        pageinfo.addElement(new Entry());
      }
    }
    /**
     * @return true falls Page schon gelesen.
     */
    /*======================================================================*/
    public boolean knownPage(int page)  {
    /*======================================================================*/
      return page < pageinfo.size();
    }

   /**
    * Verwaltung der Offsets
    */
    /*======================================================================*/
    public int getLineOffset(int page)  {
    /*======================================================================*/
      Entry entry = (Entry)pageinfo.elementAt(page);
      return entry.lineoffset;
    }
    
    /*======================================================================*/
    public void setLineOffset(int page, int lineoffset)  {
    /*======================================================================*/
      Entry entry = (Entry)pageinfo.elementAt(page);
      entry.lineoffset = lineoffset;
    }
  }
    /**
   * Statische Klasse für die Verwaltung der Druckseiten in JDK 1.2.
   */
  /*------------------------------------------------------------------------*/
  static class Entry  {
  /*------------------------------------------------------------------------*/
    public int lineoffset;
    /*======================================================================*/
    public Entry()    {
    /*======================================================================*/
      this.lineoffset = -1;
    }
  }
}
