/* Miniplaner.java */

import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.awt.event.*;
import javax.swing.*;
import java.io.BufferedReader;
import java.io.FilenameFilter;
import java.io.IOException;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.prefs.Preferences;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
 
/*--------------------------------------------------------------------------*/
public class Miniplaner extends JFrame implements ActionListener     {
/*--------------------------------------------------------------------------*/
  private static final long serialVersionUID = 1L;
  private static final String VERSION = "3.3";
  private static final String LATEST_RELEASE_API =
      "https://api.github.com/repos/johannes204/Miniplaner/releases/latest";
  private static final String RELEASES_URL =
      "https://github.com/johannes204/Miniplaner/releases/latest";
  private static final Pattern RELEASE_TAG_PATTERN =
      Pattern.compile("\"tag_name\"\\s*:\\s*\"([vV]?\\d+(?:\\.\\d+){1,2})\"");
  private static final String DESKTOP_LAUNCHER_SKIP_COUNT =
      "desktopLauncherPromptSkipCount";
                              /** Auflistung aller Minis(-> max Anzahl)     */
  private Minie alle[] = new Minie[MinieSize.NUMBER_MINIES];
                              /** momentane Anzahl aller Ministanten        */
  private int menge;
                              /** Auflistung der Statusinformationenen
                                *  der Felder                               */
  private FeldInformationen felder[] = new FeldInformationen[MinieSize.NUMBER_MESSEN];
                              /** Notwendig für Rückgängig-Befehl           */
  private FeldInformationen felderRuck[] = new FeldInformationen[felder.length];
                              /** Notwendig für BigL_MouseUp.
                                * Speichert Maus"koordinaten" 
                                * bei MouseDown (die Aktion wird aus
                                * Kompatibilitätsgrunden simuliert          */
  private Point Maus = new Point(-1,-1);
                              /** Monat + Jahr Auswahl 
                                * bei der Messe-Kalender                    */
  private String monatText = "";
                              /** Abspeicherungsdateiname                   */
  public String mypathstring = ""; 
                              /** temporäre Hilfsdatei                      */
  public String save = new String(File.separator + "Minies.txt");
  public String save2 = new String(File.separator + "Ansicht.txt");
  private String save3 = new String(File.separator + "AUTOSAVE.cri");
  private String fileDialogFilterSave3 = new String(".cri");
  private String save4 = new String(File.separator + "Einstellungen.txt");
  public String save5 = new String(File.separator + "Standardmessen.txt");
  public String lockFile = new String(File.separator + "Lock.txt");
  
                              /** FileDialog  für "Öffnen" 
                                *  "Speichern unter"                        */
  private FileDialog openFileDialog = null;
                              /** Timer Emulation .
                                * In Java eine Thread für Timer bringt
                                * SWING in Schwierigkeit                    */
  private MyTimer timer = null;
  
                              /** Farbe normal                              */
  private JMenuItem menuFarbe;
                              /** Menü Ministranten                         */
  private JMenu menuMinistranten;
  private JMenuItem menuRuck;
  private JCheckBoxMenuItem menuAutosave;
  private JCheckBoxMenuItem menuAlter;
                              /** Hauptpanel                                */
  private Container panel; 
                              /** Bild für Ministranten-Auswahl             */
  private MessenMiniesLabel BigL = null;
                              /** Zeilenende                                */
  private String lineSeparator;
  
                              /** Position Frame x beim Laden               */
  private int locationFramex = 0;
                              /** Position Frame y beim Laden               */
  private int locationFramey = 0;
                              /** Größe Frame x beim Laden                  */
  private int sizeFramex = 0;
                              /** Größe Frame y beim Laden                  */
  private int sizeFramey = 0;
                              /** Windows State beim Laden                  */
  private int statusFrame = 0;
  private Rectangle normalBounds;
                              /** Autosave Zeit beim Laden                  */
  private int timeriFrame = 0;
                             /** Minis nach Alter auflisten  beim Laden    */
  private String alterFrame = new String("");
   
                              /** Minis nach Alter auflisten                */
  private boolean alter = false;
    
 
  
  /*========================================================================*/
  public Miniplaner()  {
  /*========================================================================*/
    super("Miniplaner " + VERSION);
    lineSeparator = System.getProperty("line.separator");
    addWindowListener(new MyClosing(true));
    addComponentListener(new ComponentAdapter() {
      public void componentMoved(ComponentEvent event) {
        rememberNormalBounds();
      }

      public void componentResized(ComponentEvent event) {
        rememberNormalBounds();
      }
    });
    mypathstring = getApplicationDirectory();
    assignIcon();
    mypathstring = new File(mypathstring, "Daten").getAbsolutePath();
    File dataDirectory = new File(mypathstring);
    if (!dataDirectory.isDirectory() && !dataDirectory.mkdirs())
      throw new IllegalStateException("Das Datenverzeichnis konnte nicht erstellt werden: " + mypathstring);
    boolean initret = initMiniplaner();      /* Initialisierung der Daten */
    
    if (initret != true) {                           /* Fehler aufgetreten  */
      this.setVisible(false);
      this.dispose();
      System.exit(0);
     }

    JMenuBar menubar = new JMenuBar();         /* Aufbau der Menue's        */
    menubar.add(createMenuDatei()); 
    menubar.add(createMenuBearbeiten()); 
    menubar.add(createMenuExtras());
    menubar.add(createMenuHilfe());
    setJMenuBar(menubar);
    initLabelsMiniplaner();
     
    if (timer.getInterval() >= 120000)  {
      timer.start();
      menuAutosave.setState(true);
    }
    if (getAlterOn())         /* Auflisten der Minis nach Alter einschalten*/
      menuAlter.setState(true); 
    else                       /* Auflisten der Minis nach Alter ausschalten*/
      menuAlter.setState(false);
     
   boolean end = true;                         
   if (end)return;
                                                     /* nur für Test        */  
    try    {
       BigL.setTextAll(                                                /* Column      */
        	                            /* Column                           */
    		                            /* 0 row 0,1  ; String TextLeft[]   */
        new String[] {"Manfred Michael Mustermann", "Sissi"},
                                        /* 1 row 0,1  ;
                                         *  String TextLeftZaehl[]          */
        new String[] {"1 W0","0 W1"},
                                        /*      ; Color BackcolorLeftZaehl[]*/
        new Color[] {Color.GRAY,Color.GRAY},
                                        /* Header 2,3 Datum,Tag,Uhrzeit 
                                         * der Messe ; String TextUp[]      */
        new String[] {"15" + lineSeparator + "Sa" + lineSeparator + 
        		      "18:" + lineSeparator + "00","17" + lineSeparator + 
        		      "Mo" + lineSeparator + "9:" + lineSeparator + "00"},
                                        /* Header 2,3 Anzahl vorgegebene
                                         * Ministranten, mit Weihrauch ;
                                         * String TextUp2[]                 */
        new String[] {"6" + lineSeparator + "W2","0" + lineSeparator + "W0"},
                                        /* Header 2,3  akt. Auswahl 
                                         * Ministranten, mit Weihrauch ;
                                         * String TextUpZaehl[]             */
        new String[] {"1" + lineSeparator + "W1","0" + lineSeparator + "W0"},
                                        /*        ; Color BackcolorUpZaehl[]*/
        new Color[] {Color.RED,Color.GREEN},
                                        /* Feld Vorbelegung ;
                                         * String TextFelder[][]            */
        new String[][] {{"X","W"},{"",""}},
                                        /* ; Color Background[][]           */
        new Color[][] {{Color.WHITE,Color.WHITE},{Color.WHITE,Color.GRAY}});
      BigL.setVisible(true);
      BigL.showLabel(false);
    }
    catch (Exception fehler)    {
      JOptionPane.showMessageDialog(this,
          "Die automatische Voransicht funktioniert nicht." + lineSeparator +
          fehler.toString(),
          "Fehler",
          JOptionPane.INFORMATION_MESSAGE);
    }
  }
  
  /**
   * Icon der Anwendung
   */
  /*========================================================================*/
  private void assignIcon()  {
  /*========================================================================*/
    Image img = getToolkit().getImage(
        new File(getApplicationDirectory(), "ministranticon.gif").getPath());
    MediaTracker mt = new MediaTracker(this);

    mt.addImage(img, 0);
    try {      /* Warten, bis das Image vollständig geladen ist, */
      mt.waitForAll();
    } catch (InterruptedException e) {
      //nothing
    }
    setIconImage(img);
  }

  static String getApplicationDirectory() {
    File workingDirectory = new File(System.getProperty("user.dir"));
    if (workingDirectory.getName().equalsIgnoreCase("bin")) {
      return workingDirectory.getAbsolutePath();
    }
    File binDirectory = new File(workingDirectory, "bin");
    if (binDirectory.isDirectory()) {
      return binDirectory.getAbsolutePath();
    }

    try {
      java.net.URL codeLocation = Miniplaner.class.getProtectionDomain()
          .getCodeSource().getLocation();
      if (codeLocation == null) {
        throw new IllegalStateException("Der Speicherort der Anwendung ist nicht verfügbar.");
      }

      File location = new File(codeLocation.toURI());
      File directory = location.isDirectory() ? location : location.getParentFile();
      if (directory == null) {
        throw new IllegalStateException("Das Anwendungsverzeichnis konnte nicht bestimmt werden.");
      }
      return directory.getAbsolutePath();
    } catch (URISyntaxException fehler) {
      throw new IllegalStateException("Das Anwendungsverzeichnis konnte nicht bestimmt werden.", fehler);
    }
  }

  /**
   * Initialisierung der Daten
   */
  /*========================================================================*/
  public boolean initMiniplaner() {
  /*========================================================================*/
                                               /* aller Minis initialisieren*/
    for (int x = 0; x < alle.length; x++) {
       alle[x] = new Minie();
    }
    for (int x = 0; x < felder.length; x++)    {
      felder[x] = new FeldInformationen();
      felder[x].Messe = new MesseKalender();
      felderRuck[x] = new FeldInformationen();
    }
    felder[0].Messe = new MesseKalender(0);
    
    boolean einstret = EinstellungenLaden();
    if (einstret != true)
      return (false);                                /* Fehler aufgetreten */
    MiniesLaden();
    panel = getContentPane();
    panel.setBackground(Color.lightGray);

    int maxX=getSize().width-getInsets().left-getInsets().right;
    int maxY=getSize().height-getInsets().top-getInsets().bottom;
     
                                       /* Einziges Steuerelementefeld     */
    BigL = new MessenMiniesLabel(this, panel);
    AnsichtLaden(BigL, true);
        
    doofeSprueche();
    return (true);
  }
  
  /**
   * Einstellungen laden (d.h.Position, Größe, Status, Autosavezeit)
   */
  /*========================================================================*/
  private boolean EinstellungenLaden()   {
  /*========================================================================*/
    String datenkette = "";
    int indx;
    String klamm = null;
    boolean pruf = true;

    boolean lockExists = true;                          /* lock-Datei vorhanden */
    File lock = new File(mypathstring + lockFile);
    try {
      lockExists = lock.createNewFile();
    }
    catch (IOException fehler) {
      JOptionPane.showMessageDialog(this,
    	  "Fehler bei der Sperrdatei (Datei=\"" + mypathstring + lockFile + "\") aufgetreten :"  + lineSeparator + 
          fehler.toString(), 
          "Fehler",
          JOptionPane.ERROR_MESSAGE);
    }

    if (lockExists != true){
/*
      JOptionPane.showMessageDialog(this,
    	  "Das System meldet : die Anwendung (\"Miniplaner\") ist noch geladen." + lineSeparator + 
          "Falls die Anwendung nicht geladen ist, ist ein Fehler aufgetreten. " + lineSeparator +
          "In diesem Fall muß man die Datei \"" + mypathstring + lockFile + "\" löschen " + lineSeparator +
          "und die Anwendung neu starten", 
          "Fehler",
          JOptionPane.ERROR_MESSAGE); 
*/
      int yes =    JOptionPane.showConfirmDialog(this,
          "Das System meldet : die Anwendung (\"Miniplaner\") ist noch geladen." + lineSeparator + 
          "Falls die Anwendung nicht geladen ist, ist ein Fehler aufgetreten. " + lineSeparator +
          "In diesem Fall muß man die Datei \"" + mypathstring + lockFile + "\" löschen " + lineSeparator +
          "und die Anwendung neu starten" + lineSeparator +
          "Möchten Sie die Sperre (Datei=\"" + mypathstring + lockFile + "\" sofort löschen ?", 
          "Fehler",
          JOptionPane.YES_NO_OPTION);
       if (yes == DialogResult.YES)    {
         lock.delete();
       }  
       return (false);
    }
    lock.deleteOnExit();                     /* Datei bei Beendigung löschen*/

    try {                                          /* Sicherheits try-catch */
                                     /* Aus "Einstellungen.txt"-Datei lesen */
      try  {
        datenkette = Utf8TextFiles.read(mypathstring + save4);
      }
      catch (IOException fehler) {
        JOptionPane.showMessageDialog(this,
            "Fehler beim Laden der Einstellungen" + lineSeparator + 
            "Bitte überprüfen Sie die Einstellung von Autosave" + lineSeparator +
            fehler.toString(),
            "Datei nicht gefunden",
            JOptionPane.INFORMATION_MESSAGE);
      }
      int locationx = 0;
      int locationy = 0;
      int sizex = 0;
      int sizey = 0;
      int status = 0;
      int timeri = 0;

                                                     /* Startposition       */
      indx = datenkette.indexOf(MinieSize.miwina);
      if (indx < 0)                                  /* <Main Window>       */
        pruf = false;                                /* Fehler aufgetreten  */
      if (pruf == true) {
        datenkette = datenkette.substring(indx + MinieSize.miwina.length());
        indx = datenkette.indexOf(MinieSize.miwinpos);
        if (indx < 0)                                /* <Window Position    */
          pruf = false;                              /* Fehler aufgetreten  */
        else
          datenkette = datenkette.substring(indx + MinieSize.miwinpos.length());
      }
      if (pruf == true) {
        indx = datenkette.indexOf(MinieSize.miwinposx);
        if (indx < 0)                                /* X=                  */
          pruf = false;                              /* Fehler aufgetreten  */
        else {
          datenkette = datenkette.substring(indx + MinieSize.miwinposx.length());
          klamm = datenkette.substring(0, datenkette.indexOf(MinieSize.miwinposy));
          String value = getMinistrantValue(klamm);
          if (value != null) {
            Integer p1 = Integer.valueOf(value);
            locationx = p1.intValue();
          }
          else
            pruf = false;                            /* Fehler aufgetreten  */
        }
        if (pruf == true) {
          indx = datenkette.indexOf(MinieSize.miwinposy);
          if (indx < 0)                              /* Y=                  */
            pruf = false;                            /* Fehler aufgetreten  */
          else {
            datenkette = datenkette.substring(indx + MinieSize.miwinposy.length());
            klamm = datenkette.substring(0, datenkette.indexOf(MinieSize.mitokenee));
            String value = getMinistrantValue(klamm);
            if (value != null) {
              Integer p2 = Integer.valueOf(value);
              locationy = p2.intValue();
            }
            else
              pruf = false;                          /* Fehler aufgetreten  */
          }
        }
      }
                                                     /* Startgröße          */
      if (pruf == true) {
        indx = datenkette.indexOf(MinieSize.miwinsize);
        if (indx < 0)                                /* <Window Size        */
          pruf = false;                              /* Fehler aufgetreten  */
        else
          datenkette = datenkette.substring(indx + MinieSize.miwinsize.length());
      }
      if (pruf == true) {
        indx = datenkette.indexOf(MinieSize.miwinsizew);
        if (indx < 0)                                /* Width=              */
          pruf = false;                              /* Fehler aufgetreten  */
        else {
          datenkette = datenkette.substring(indx + MinieSize.miwinsizew.length());
          klamm = datenkette.substring(0, datenkette.indexOf(MinieSize.miwinsizeh));
          String value = getMinistrantValue(klamm);
          if (value != null) {
            Integer p1 = Integer.valueOf(value);
            sizex = p1.intValue();
          }
          else
            pruf = false;                            /* Fehler aufgetreten  */
        }
        if (pruf == true) {
          indx = datenkette.indexOf(MinieSize.miwinsizeh);
          if (indx < 0)                              /* Height=             */
            pruf = false;                            /* Fehler aufgetreten  */
          else {
            datenkette = datenkette.substring(indx + MinieSize.miwinsizeh.length());
            klamm = datenkette.substring(0, datenkette.indexOf(MinieSize.mitokenee));
            String value = getMinistrantValue(klamm);
            if (value != null) {
              Integer p2 = Integer.valueOf(value);
              sizey = p2.intValue();
            }
            else
              pruf = false;                          /* Fehler aufgetreten  */
          }
        }
      }
                                                     /* Status              */
      if (pruf == true) {
        indx = datenkette.indexOf(MinieSize.miwinstate);
        if (indx < 0)                                /* <Window State=      */
          pruf = false;                              /* Fehler aufgetreten  */
        else {
          datenkette = datenkette.substring(indx + MinieSize.miwinstate.length());
          klamm = datenkette.substring(0, datenkette.indexOf(MinieSize.mitokenee));
          String value = getMinistrantValue(klamm);
          if (value != null) {
            Integer p1 = Integer.valueOf(value);
            status = p1.intValue();
          }
          else
            pruf = false;                            /* Fehler aufgetreten  */
        }
      }
                                                     /* Autosave            */
      if (pruf == true) {
        indx = datenkette.indexOf(MinieSize.miwinsave);
        if (indx < 0)                             /* <Window Autosave Time= */
          pruf = false;                              /* Fehler aufgetreten  */
        else {
          datenkette = datenkette.substring(indx + MinieSize.miwinsave.length());
          klamm = datenkette.substring(0, datenkette.indexOf(MinieSize.mitokenee));
          String value = getMinistrantValue(klamm);
          if (value != null) {
            Integer p1 = Integer.valueOf(value);
            timeri = p1.intValue();
          }
          else
            pruf = false;                            /* Fehler aufgetreten  */
        }
      }
                                                     /* Alter               */
      if (pruf == true) {
        indx = datenkette.indexOf(MinieSize.miwinage);
        if (indx < 0)                                /* <Window Sort Age=   */
          pruf = false;                              /* Fehler aufgetreten  */
        else {
          datenkette = datenkette.substring(indx + MinieSize.miwinage.length());
          klamm = datenkette.substring(0, datenkette.indexOf(MinieSize.mitokenee));
          String value = getMinistrantValue(klamm);
          if (value != null) {
            if (value.equals("Y"))
              alter = true;    /* Auflisten der Minis nach Alter einschalten*/
            else
              alter = false;   /* Auflisten der Minis nach Alter ausschalten*/
            alterFrame = value;
          }
          else
            pruf = false;                            /* Fehler aufgetreten  */
        }
      }
      if (pruf == true) {
        indx = datenkette.indexOf(MinieSize.miwine);
        if (indx < 0)                                /* </Main Window>      */
          pruf = false;                              /* Fehler aufgetreten  */
      }
      
      if (pruf != true)
        JOptionPane.showMessageDialog(this,
            "Fehler bei den Einstellungen (Datei=\"" + mypathstring + save4 + "\") aufgetreten." ,
            "Fehler",
            JOptionPane.INFORMATION_MESSAGE);
      
      locationFramex = locationx;               /* Position Frame x b. Laden*/
      locationFramey = locationy;               /* Position Frame y b. Laden*/
      sizeFramex = sizex;                       /* Größe Frame x beim Laden */
      sizeFramey = sizey;                       /* Größe Frame y beim Laden */
      statusFrame = status;                     /* Windows State beim Laden */
      timeriFrame = timeri;                     /* Autosave Zeit beim Laden */
      
      if (timeri < 60000)
        timeri = 60000;
      timer = new MyTimer();
      timer.setInterval(timeri);                        /* in Millisekunden */
       
      setWindowBoundsOnScreen(locationx, locationy, sizex, sizey);
      normalBounds = new Rectangle(getBounds());
      this.setBackground(Color.lightGray);
      setExtendedState(status);
      this.setVisible(true);
    }

    catch (Exception fehler)  {
      JOptionPane.showMessageDialog(this,
          "Fehler beim Übernehmen der Einstellungen." + lineSeparator + 
          "Überprüfen Sie bitte vor allem die Einstellung des Autosaves." + lineSeparator + 
          fehler.toString(),
          "Fehler in der Einstellungs-Abspeicherung",
          JOptionPane.INFORMATION_MESSAGE);
      this.setVisible(true);
     }
    return (true);
  }

  private void setWindowBoundsOnScreen(int x, int y, int width, int height) {
    Rectangle usableBounds = GraphicsEnvironment.getLocalGraphicsEnvironment()
        .getMaximumWindowBounds();
    setBounds(getVisibleWindowBounds(usableBounds, x, y, width, height));
  }

  private void rememberNormalBounds() {
    if (getExtendedState() == NORMAL)
      normalBounds = getBounds();
  }

  static Rectangle getVisibleWindowBounds(Rectangle usableBounds, int x, int y,
                                          int width, int height) {
    int visibleWidth = Math.max(1, Math.min(width, usableBounds.width));
    int visibleHeight = Math.max(1, Math.min(height, usableBounds.height));
    Rectangle savedBounds = new Rectangle(x, y, width, height);
    if (width > 0 && height > 0 && usableBounds.contains(savedBounds)) {
      return new Rectangle(x, y, visibleWidth, visibleHeight);
    }
    return new Rectangle(
        usableBounds.x + (usableBounds.width - visibleWidth) / 2,
        usableBounds.y + (usableBounds.height - visibleHeight) / 2,
        visibleWidth, visibleHeight);
  }
  
  /**
   * Minis laden (falls Geburtsdatum noch nicht vorhanden, wird die Datei
   * "Minies.txt" ergänzt und gleich neu geschrieben.
   */
  /*========================================================================*/
  private void MiniesLaden()  {
  /*========================================================================*/
    String datenkette = new String();
    String datenalt = new String();
    
    boolean wieder = true;                     /* Geburtstag nicht vorhanden*/
    
     try {                                         /* Sicherheits try-catch */
       while (wieder == true) {                       /* Wiederholtes Lesen */
                    /* Aus "Minies.txt"-Datei lesen. In alle-Format bringen */
        int zahl = 0;
        try  {
          datenkette = Utf8TextFiles.read(mypathstring + save);
        }
        catch (IOException fehler) {
          JOptionPane.showMessageDialog(this,
              "Fehler beim Laden der Datei " + mypathstring + save + lineSeparator + 
              "Es stehen deshalb keine Namen zur Verfügung" + lineSeparator + 
              fehler.toString(),
              "Datei nicht gefunden",
              JOptionPane.INFORMATION_MESSAGE);
          menge = 0;
          return;
        }

        int ig =datenkette.indexOf(MinieSize.minamea);
        if (ig < 0) {            /* kein Geburtstag vorhanden (altes Format)*/
                                 /* Umwandeln des Textes in Minie-Format    */
          for (; 0 < datenkette.length();) {
            if (zahl >= alle.length) {
              JOptionPane.showMessageDialog(this,
                  "Die Datei enthält mehr als " + MinieSize.NUMBER_MINIES +
                  " Ministranten. Weitere Einträge werden nicht geladen.",
                  "Zu viele Ministranten",
                  JOptionPane.INFORMATION_MESSAGE);
              menge = MinieSize.NUMBER_MINIES;
              return;
            }
            int boobeginn = datenkette.indexOf("<");
            alle[zahl].Name = datenkette.substring(0,boobeginn);

                   /* alle nicht-können Tage Standardwert zuweisen (0-Wert) */
            for (int y = 0; y < alle[0].kannNicht.length; y++)
              alle[zahl].kannNicht[y] = new MesseKalender(0);
                                            /* nicht-können Tage übernehmen */
            for (int y = 0; y < alle[0].kannNicht.length; y++) {
                                  /* keine weiteren Tage mehr zu übernehmen */
              if (datenkette.substring(boobeginn + 1 + 7*y).startsWith(">"))
                break;
                           /* Abspeicherung in Form: "Name"<Whh:mm,Whh:mm><
                            * wo W eine Zahl von 0 bis 6 den Wochentag angibt,
                            * SS zwei Ziffern für die Stunden sind,
                            * MM entsprechend bei Minuten,
                            * das letzte Zeichen WeihFhk angibt             */
                            /* Normierung auf 2.1.2000 (Sonntag) - 8.1.2000 */
              Integer pwochentag = Integer.valueOf(datenkette.substring(boobeginn + 1 + 7*y, boobeginn + 2 + 7*y));
              Integer pstunde = Integer.valueOf(datenkette.substring(boobeginn + 2 + 7*y, boobeginn + 4 + 7*y));
              Integer pminute = Integer.valueOf(datenkette.substring(boobeginn + 5 + 7*y, boobeginn + 7 + 7*y));
              int twochentag = pwochentag.intValue();  /* Wochentag 0 bis 6 */
              int tstunde = pstunde.intValue();        /* Stunde            */
              int tminute = pminute.intValue();        /* Minute            */
              alle[zahl].kannNicht[y] = new MesseKalender(2000, 1, 2 + twochentag, tstunde, tminute);
            }
                         /* z.B. Simonetto Bernardo<>> d.h. Weihrauch fähig */
            if (datenkette.substring(datenkette.indexOf(">") +1).startsWith(">"))
              alle[zahl].WeihFhk = true;             /* Weihrauch fähig     */
            else
              alle[zahl].WeihFhk = false;            /* Weihrauch unfähig   */
                                                 /* Ministrant neue Struktur*/
            /* Minie-Object mit geburtsdatum ergänzen !!!*/
                                                     /* Dummy Geburtsdatum  */
            alle[zahl].Geburtsdatum = new String ("19700101");
            String datenminie = createMinistrantXml(alle[zahl]); 
            datenalt = datenalt + datenminie;
            zahl++;
            datenkette = datenkette.substring(datenkette.indexOf(">") + 2);
          }
          menge = zahl;
          datenalt = datenalt.substring(0, (datenalt.length() - lineSeparator.length()));
          try    {          /* neues Format auf Datei "Minies.txt" schreiben */
            Utf8TextFiles.write(mypathstring + save, datenalt);
          }    
          catch (IOException fehler)    {
            JOptionPane.showMessageDialog(this,
                "Fehler beim Speichern der Datei " + mypathstring + save + lineSeparator +
                fehler.toString(),
                "Großes Problem",
                JOptionPane.INFORMATION_MESSAGE);
          }
          wieder = true;                             /* neues Format lesen  */
          datenkette = new String();
        }
        else {                                        /* Datei neues Format */
                                     /*Umwandeln des Textes in Minie-Format */
          for (; 0 < datenkette.length();) {
            int boobeginn = datenkette.indexOf(MinieSize.minamee);
            if (boobeginn < 0)                      /* kein Eintrag mehr    */
              break;
            String minitoch = datenkette.substring(0, boobeginn + MinieSize.minamee.length());
                                                    /* Minie-Object erzeugen*/ 
            Minie minih = createMinistrantMinie(minitoch);
            if (minih == null) {                     /* Fehler aufgetreten  */
              menge = 0;
              return;
            }
            if (zahl >= alle.length) {
              JOptionPane.showMessageDialog(this,
                  "Die Datei enthält mehr als " + MinieSize.NUMBER_MINIES +
                  " Ministranten. Weitere Einträge werden nicht geladen.",
                  "Zu viele Ministranten",
                  JOptionPane.INFORMATION_MESSAGE);
              menge = zahl;
              return;
            }
            alle[zahl] = minih;                      /* Eintrag bilden      */
            zahl++;
            if (zahl >= alle.length) {
              JOptionPane.showMessageDialog(this,
                  "Fehler beim Bearbeiten der Ministranten (Anzahl Ministranten " + zahl + " zu gross)",
                  "Fehler", 
                  JOptionPane.ERROR_MESSAGE);
              menge = 0;
              return;
            }
            datenkette = datenkette.substring(boobeginn + MinieSize.minamee.length());
            for (; 0 < datenkette.length();) {
              int separator = datenkette.indexOf(lineSeparator);
              if (separator != 0)
                break;
              datenkette = datenkette.substring(lineSeparator.length());
            }
           }
          menge = zahl;
         wieder = false;                            /* neues Format (fertig)*/ 
        }
      }
      boolean alt = getAlterOn();
      boolean sort;
      if (alt) {             /* Auflisten der Minis nach Alter eingeschaltet*/
        sort = sortAlter(alle, menge);    /* Ministranten nach Alter ordnen */
        if (sort == false) {
          menge = 0;                                 /* Fehler aufgetreten  */
          return;
        }
      } 
    }
    catch (Exception fehler)  {
      JOptionPane.showMessageDialog(this,
          "Fehler beim Anzeigen der Ministranten, obwohl das Laden der Datei funktioniert haben müsste.\rFehler;" + lineSeparator +
          fehler.toString(),
          "Fehler", 
          JOptionPane.ERROR_MESSAGE);
      menge = 0;
      return;
    }
  }

 
  /**
   * Alle Eintragungen, die noch nur im Speicher sind 
   * (z.B. Auswahl von Ministranten für Messen), vernichten
   */
  /*========================================================================*/
  private void menuNeu_click(Object source, boolean dialog)    {
  /*========================================================================*/
    try  {                                         /* Sicherheits try-catch */
      if ((!felder[0].Messe.equals(new MesseKalender(0))) &&
          (dialog == true))  {
        int msg = JOptionPane.showConfirmDialog(this,
                     "Dieser Befehl verwirft alle nicht abgespeicherten Daten. Weitermachen?",
                     "Meist nervige Sicherheitsabfrage",
                     JOptionPane.YES_NO_OPTION);
        if (msg == DialogResult.NO)
          return;
      }
            
      for (int x = 0; x < felder.length; x++)
        felder[x].Messe = new MesseKalender(0);
        
      for (int x = 0; x < felder.length; x++)        {
        felder[x] = new FeldInformationen();
        felderRuck[x] = new FeldInformationen();
      }
      felder[0].Messe = new MesseKalender(0);
                                /* Wechseln Ministranten-Ordnung zugelassen */
      menuAlter.setEnabled(true);
      menuMinistranten.setEnabled(true);
    }
    catch (Exception fehler) {
      JOptionPane.showMessageDialog(this,
          "Beim Löschen der Daten ist folgender Fehler aufgetreten, " + lineSeparator + 
          "weshalb die Bildschirmansicht nicht aktualisiert wurde:" + lineSeparator +
          fehler.toString(),
          "Fehler", 
          JOptionPane.ERROR_MESSAGE);
      return;
    }
    initLabelsMiniplaner();
  }
  
  /**
   * Öffnen "Autosave" Datei
   */
  /*========================================================================*/
  private void menuOffnen_click(Object source, ActionEvent e)    {
  /*========================================================================*/
    try  {                                         /* Sicherheits try-catch */
                              /* Titel muss mit dem Text in der if Anweisung
                               * im openFileDialog_click übereinstimmen     */
      openFileDialog = new FileDialog(this, "Öffnen", FileDialog.LOAD);
      openFileDialog.setDirectory(mypathstring);
      openFileDialog.setFile(new File(save3).getName());
      openFileDialog.pack();
                              /* setFilenameFilter() ist in Windows
                               *  vorhanden aber ohne Code                 */
      FilenameFilter filter = new DirFilter(fileDialogFilterSave3);
      openFileDialog.setFilenameFilter(filter);
      openFileDialog.setVisible(true);
      openFileDialog_fileOk();                       /* Datei -> Speicher   */
      menuAlter.setEnabled(false);  /*Wechseln Ministranten-Ordnung gesperrt*/
      menuMinistranten.setEnabled(false);    /* keine Änderung Ministranten */
    }
    catch (Exception fehler)    {
      JOptionPane.showMessageDialog(this,
          "Aus unbekannten Gründen ist das Öffnen des Dialogs nicht möglich." + lineSeparator + 
          "Fehler:" + lineSeparator +
          fehler.toString(),
          "Fehler", 
          JOptionPane.ERROR_MESSAGE);
    }
  }
  
  /**
    * Speichern
     */
  /*========================================================================*/
  private void menuSpeichern_click(Object source, ActionEvent e)    {
  /*========================================================================*/
    try  {                                         /* Sicherheits try-catch */
      openFileDialog = new FileDialog(this, "Speichern unter", FileDialog.SAVE);
      openFileDialog.setDirectory(mypathstring);
      openFileDialog.setFile(new File(save3).getName());
      openFileDialog.pack();
                               /* setFilenameFilter() ist in Windows
                               *  vorhanden aber ohne Code                 */
      FilenameFilter filter = new DirFilter(fileDialogFilterSave3);
      openFileDialog.setFilenameFilter(filter);
      openFileDialog.setVisible(true);
      openFileDialog_fileOk();                       /* Daten -> Datei      */
      }
    catch (Exception fehler)    {
      JOptionPane.showMessageDialog(this,
          "Aus unbekannten Gründen ist das Öffnen des Dialogs nicht möglich." + lineSeparator + 
          "Fehler:" + lineSeparator +
          fehler.toString(), 
          "Fehler", 
          JOptionPane.ERROR_MESSAGE);
      return;
    }
  }
  
  /**
   * Eigentlicher Ort des Abspeicherns und Öffnens
   */
  /*========================================================================*/
  private void openFileDialog_fileOk()    {
  /*========================================================================*/
                                    /* String der die Abspeicherung enthält */
    String datenkette = new String();
    int anzmessen = 0;                                 /* Anzahl der Messen */
                                /* Array anhand dessen überprüft werden wird,
                                 * ob nämlicher Name bereits Daten erhielt  */
    boolean ubtr[] = new boolean[alle.length];
                                /* hier werden die Namen eingetragen, 
                                 * die zwar in der Abspeicherung,
                                 * aber nicht unter alle existieren         */
    String fehlen = new String("");
                                /* die Nummern in alle derjenigen,
                                 * über die nichts abgespeichert war        */
    int ifehlen[] = new int[menge];
    
    String hfile = openFileDialog.getFile();                  /* Datei Name */
    if (hfile == null)                     /* keine Datei-Auswahl getroffen */
      return;
    File selectedFile = new File(hfile);
    if (!selectedFile.isAbsolute() && openFileDialog.getDirectory() != null) {
      selectedFile = new File(openFileDialog.getDirectory(), hfile);
    }
    
    if (openFileDialog.getTitle().equals("Speichern unter")) {
      try  {                                        /* Sicherheits try-catch */
                                            /* Anzahl der Messen feststellen */
        boolean terminatorGefunden = false;
        for (int x = 0; x < felder.length; x++)
          if (felder[x].Messe.equals(new MesseKalender(0)))    {
            anzmessen = x;
            terminatorGefunden = true;
            break;
          }
        if (!terminatorGefunden)
          anzmessen = felder.length;
            
                                            /* Messen felder.messe eingeben */
        for (int x = 0; x < anzmessen; x++)    {
          long messeMillis = felder[x].Messe.getTimeinMillis();
          Long timeMesse = Long.valueOf(messeMillis);
          datenkette = datenkette + timeMesse.toString() + "<";
          if (felder[x].Marker)
            datenkette = datenkette + "j<";
          else
            datenkette = datenkette + "n<";
          datenkette = datenkette + felder[x].Soll.x + "<";
          datenkette = datenkette + felder[x].Soll.y + "<";
          datenkette = datenkette + Base64.getEncoder().encodeToString(
              felder[x].Kommentar.getBytes(StandardCharsets.UTF_8)) + "<";
        }
        datenkette = datenkette + "<";
        
                 /* Namen und Zuweisung: x, w, weiß (= h) oder grau (= g) */
        for (int y = 0; y < menge; y++)    {
          datenkette = datenkette + alle[y].Name + "<";
          for (int x = 0; x < anzmessen; x++)    {
            if (felder[x].kannMinie[y] == false)
              datenkette = datenkette + "g";
            else {
              if (felder[x].Inf[y] == FeldInformationen.MINISTRIEREN_NORMAL)
                datenkette = datenkette + "x";
              else if (felder[x].Inf[y] == FeldInformationen.MINISTRIEREN_WEIHRAUCH)
                datenkette = datenkette + "w";
              else 
                datenkette = datenkette + "h";
              }
            }
            datenkette = datenkette + "<<";
          }
          datenkette = datenkette + "<";
       }
       catch (Exception fehler)    {
         JOptionPane.showMessageDialog(this,
             "Fehler beim Formatieren der Daten. Deshalb wird nicht abgespeichert. Fehler:" + lineSeparator +
             fehler.toString(),
             "Fehler",
             JOptionPane.ERROR_MESSAGE);
        return;
      }
                                                     /* Speichern           */
      try    {
        Utf8TextFiles.write(selectedFile.getPath(), datenkette);
      }
      catch (Exception fehler)  { /* Sicherheitshalber alle Fehler abfangen */
        JOptionPane.showMessageDialog(this,
            "Fehler beim Speichern der Datei " + selectedFile + " :"+ lineSeparator + 
            fehler.toString(), 
            "Großes Problem", 
            JOptionPane.INFORMATION_MESSAGE);
        return;
      }
    }
        
                                                    /* Zweiter Teil: Öffnen */
    else if (openFileDialog.getTitle().equals("Öffnen")) {
      try    {
        datenkette = Utf8TextFiles.read(selectedFile.getPath());
      }
      catch (Exception fehler)  {          /* sicherheitshalber alle Fehler */
         JOptionPane.showMessageDialog(this,
             "Fehler beim Laden der Datei " + selectedFile + " :"  + lineSeparator +
             fehler.toString(), 
             "Großes Problem",
             JOptionPane.INFORMATION_MESSAGE);
        return;
      }
      try  {                                        /*Sicherheits try-catch */
                                     /* Löschen der bisherigen Eintragungen */
        this.menuNeu_click(new Object(), false);
            
                                            /* Messen felder.messe einlesen */
        boolean terminatorGefunden = false;
        for (int x = 0; x < felder.length; x++)    {
          if (datenkette.startsWith("<"))    {
            anzmessen = x;
            terminatorGefunden = true;
            break;
          }
                                                     /* Messe Kalender      */
          String timeMesseMillis = datenkette.substring(0, datenkette.indexOf("<"));
          Long p1 = Long.valueOf(timeMesseMillis);
          felder[x].Messe = new MesseKalender(p1.longValue()); 
          
          datenkette = datenkette.substring(datenkette.indexOf("<") + 1);
          if (datenkette.startsWith("j"))            /* Farbe               */
            felder[x].Marker = true;
          else
            felder[x].Marker = false;
          datenkette = datenkette.substring(datenkette.indexOf("<") + 1);
          felder[x].Soll = new Point(0,0);  /* Anz. Ministranten + Weihrauch*/
          felder[x].Soll.x = Integer.valueOf(datenkette.substring(0, datenkette.indexOf("<"))).intValue();
          datenkette = datenkette.substring(datenkette.indexOf("<") + 1);
          felder[x].Soll.y = Integer.valueOf(datenkette.substring(0, datenkette.indexOf("<"))).intValue();
          datenkette = datenkette.substring(datenkette.indexOf("<") + 1);
          if (datenkette.startsWith("<")) {
            felder[x].Kommentar = "";
            datenkette = datenkette.substring(1);
          }
          else {
            String kommentar = datenkette.substring(0, datenkette.indexOf("<"));
            if (kommentar.length() == 0)
              felder[x].Kommentar = "";
            else
              felder[x].Kommentar = new String(Base64.getDecoder().decode(kommentar),
                                               StandardCharsets.UTF_8);
            datenkette = datenkette.substring(datenkette.indexOf("<") + 1);
          }
        }
        if (!terminatorGefunden)
          anzmessen = felder.length;
        datenkette = datenkette.substring(1);
            
                              /* Namen und Eintragungen einlesen            */
                              /* In der Abspeicherung alle Namen durchgehen */
        for (int y = 0; y < alle.length; y++)    {
                                                 /* nächsten Namen einlesen */
          String name = datenkette.substring(0, datenkette.indexOf("<"));
          datenkette = datenkette.substring(datenkette.indexOf("<") + 1);
                                           /*Suchen, ob es ihn in alle gibt */
          boolean gefunden = false;
          for (int z = 0; z < menge; z++)     {
            if (name.equals(alle[z].Name))    {      /* gefunden            */
              gefunden = true;
              ubtr[z] = true;        /* Merken, dass diese Person Daten hat */
                                                 /* Eintragungen übernehmen */
            for (int x = 0; x < anzmessen; x++) {    
              if (datenkette.substring(x,x + 1).equals("g"))
                felder[x].kannMinie[z] = false;
              else if (datenkette.substring(x,x + 1).equals("h"))
                felder[x].kannMinie[z] = true;
              else if (datenkette.substring(x,x + 1).equals("x"))    {
                felder[x].kannMinie[z] = true;
                felder[x].Inf[z] = FeldInformationen.MINISTRIEREN_NORMAL;
              }
              else if (datenkette.substring(x,x + 1).equals("w"))    {
                felder[x].kannMinie[z] = true;
                felder[x].Inf[z] = FeldInformationen.MINISTRIEREN_WEIHRAUCH;
              }
              else if (datenkette.substring(x,x + 1).equals("y"))    {
                felder[x].kannMinie[z] = true;
                felder[x].Inf[z] = FeldInformationen.MINISTRIEREN_POSSIBLE;
              }
            }
            break;
          }
        }
        if (!gefunden)
          fehlen = fehlen + name + ", ";
        datenkette = datenkette.substring(datenkette.indexOf("<<") + 2);
        if (datenkette.substring(0,1).equals("<"))
          break;                         /* Ende der Abspeicherung erreicht */
        if (y == alle.length - 1) {
          JOptionPane.showMessageDialog(this,
              "Die Datei enthält mehr als " + MinieSize.NUMBER_MINIES +
              " Ministranten. Weitere Einträge werden nicht geladen.",
              "Zu viele Ministranten",
              JOptionPane.INFORMATION_MESSAGE);
          break;
        }
        }
      }
      catch (Exception fehler)    {
        JOptionPane.showMessageDialog(this,
            "Fehler beim Konvertieren der Daten. " + lineSeparator + 
            "Der Bildschirm wurde aus Sicherheitsgründen nicht aktualisiert und weicht damit u. U. von den Daten im Speicher ab. " + lineSeparator + 
            "Wenn sie diese Aktualiserung nachholen wollen, verändern Sie einfach die Größe dieses Fensters (auf eigene Gefahr)." + lineSeparator + 
            "Fehler:" + lineSeparator + 
            fehler.toString(),
            "Fehler",
            JOptionPane.ERROR_MESSAGE);
        return;
      }
      try  {                                       /* Sicherheits try-catch */
                                           /* Wer hat keine Daten erhalten? */
        String ifehlenstring = new String();
        ifehlen[0] = -1;
        for (int x = 0, z = 0; x < menge; x++)    {
          if (ubtr[x] == false)    {
            ifehlen[z] = x;
            ifehlenstring = ifehlenstring + alle[x].Name + ", ";
            z++;
          }
        }
                                 /* showMessageDialog ausgeben              */
                                 /* In der Abspeicherung waren nur zu viele */
        if (ifehlen[0] == -1 && !fehlen.equals(""))
          JOptionPane.showMessageDialog(this,
              "Folgende Personen sind zwar in der Abspeicherung, jedoch nicht in der aktuellen Mini-Liste, weshalb sie nicht angezeigt werden:" + lineSeparator +
              fehlen , 
              "Zu viele Minis in der Abspeicherung",
               JOptionPane.INFORMATION_MESSAGE);
                               /* Es fehlen nur welche in der Abspeicherung */
        else if  (ifehlen[0] != -1 && fehlen.equals(""))
          JOptionPane.showMessageDialog(this,
              "Folgende Personen, die sich in der aktuellen Mini-Liste befinden, befinden sich nicht in der Abspeicherung:" + lineSeparator +
              ifehlenstring + lineSeparator +
              "In deren Zeilen werden automatisch die Tage an denen sie standardmäßig nicht ministrieren können, von den anderen geschieden.", 
              "Zu wenige Minis in der Abspeicherung",
              JOptionPane.INFORMATION_MESSAGE);
        else if (ifehlen[0] != -1 && !fehlen.equals(""))
          JOptionPane.showMessageDialog(this,
              "Folgende Personen sind zwar in der Abspeicherung, jedoch nicht in der aktuellen Mini-Liste, " + lineSeparator + 
              "weshalb sie nicht angezeigt werden:" + lineSeparator + 
              fehlen + lineSeparator +
              "Außerdem befinden sich folgende Personen, die in der aktuellen Mini-Liste sind, sich nicht in der Abspeicherung:" + lineSeparator + 
              ifehlenstring + lineSeparator +
              "In deren Zeilen werden automatisch die Tage an denen sie standardmäßig nicht ministrieren können, von den anderen geschieden.", 
              "Namensunterschiede", 
              JOptionPane.INFORMATION_MESSAGE);
            
                                                  /* leere Zeilen auffüllen */
        if (ifehlen[0] != -1)    {
          for (int z = 0; z < menge; z++){ /* Durchlauf der fehlenden Minis */
            if (z != 0 && ifehlen[z] == 0)
              break;
                        /* Eintragungen machen                              */
                        /* Achtung: identisch mit MiniesBearbeiten/OK_click */
            for (int x = 0; x < felder.length; x++)        {
              if (felder[x].Messe.equals(new MesseKalender(0)))
                break;
              felder[x].kannMinie[ifehlen[z]] = true;
            }
            for (int x = 0; x < felder.length; x++)        {
              if (felder[x].Messe.equals(new MesseKalender(0)))
                break;
              for (int y = 0; y < alle[0].kannNicht.length; y ++)    {
                if (alle[ifehlen[z]].kannNicht[y].equals(new MesseKalender(0)))
                  break;
                if (alle[ifehlen[z]].kannNicht[y].getDayOfWeek() == felder[x].Messe.getDayOfWeek() &&
                    alle[ifehlen[z]].kannNicht[y].getHour() == felder[x].Messe.getHour()           &&
                    alle[ifehlen[z]].kannNicht[y].getMinute() == felder[x].Messe.getMinute())    {
                  felder[x].kannMinie[ifehlen[z]] = false;
                  break;
                }
              }
            }
          }
        }
      }
      catch (Exception fehler)    {
        JOptionPane.showMessageDialog(this,
            "Fehler beim Auffüllen bzw. Wegstreichen der neuen bzw. nicht mehr vorandenen Ministranten. " + lineSeparator + 
            "Der Bildschirm wurde aus Sicherheitsgründen nicht aktualisiert und weicht damit u. U. von den Daten im Speicher ab. " + lineSeparator + 
            "Wenn sie diese Aktualiserung nachholen wollen, verändern Sie einfach die Größe dieses Fensters (auf eigene Gefahr)." + lineSeparator + 
            "Fehler:" + lineSeparator + 
            fehler.toString(),
            "Fehler",
            JOptionPane.ERROR_MESSAGE);
        return;
      }
      initLabelsMiniplaner();
    }
  }

  /**
   * Drucken
   */
  /*========================================================================*/
  private void menuDrucken_click(Object source, ActionEvent e)    {
  /*========================================================================*/
    int anzmessen = 0;      /* so viele Messen hat (bestimmung im Anschluß) */
                                           /* Wieviele Messen gibt es überhaupt */
    for (int x = 0; x < felder.length; x++)
      if (felder[x].Messe.equals(new MesseKalender(0)))    {
        anzmessen = x;
        break;
      }
    if (anzmessen < 1)                               /* keine Messe         */
      return;
    
    PrintJob printj = Toolkit.getDefaultToolkit().getPrintJob(this, "Ausdruck", null);
    if (printj == null)
      return;
    
    timer_timer(true);                               /* Autosave starten    */
                                /* Minus, weil ca. 1 inch unbedruckter Rand */
    Point druckflaeche = new Point(printj.getPageDimension().width - printj.getPageResolution(),
                                   printj.getPageDimension().height - printj.getPageResolution());
    int horalt = 0, veralt = 0;     /* diese Felder wurden bereits gedruckt */
    int hor,ver;     /* diese Felder werden nächste Schleife gedruckt(s.u.) */

    try  {                                         /* Sicherheits try-catch */
                                                   /* mit Format zufrieden? */
      int frag = JOptionPane.showConfirmDialog(this,
              "Das zu druckende Feld ist " + (BigL.getTotalLeftWidth() + (BigL.getLabelDiff().x + BigL.getLabelSize().x) * anzmessen) + 
              " Pixel breit und " + (BigL.getTotalUpHeight() + (BigL.getLabelDiff().y + BigL.getLabelSize().y) * menge) + " Pixel hoch." + lineSeparator +
              "Auf einer Seite kann ein Feld von " + druckflaeche.x + " * " + druckflaeche.y + " Pixel bedruckt werden. " + lineSeparator +
              "Sie können den benötigten Platz durch Veränderung der Bildschirm-Ansicht variieren " + lineSeparator + 
              "(oder natürlich durch das Streichen von Ministranten oder Messen)." + lineSeparator +
              "Soll so gedruckt werden?",
              "Format anpassen",
              JOptionPane.YES_NO_OPTION);
      if (frag == DialogResult.YES)  {               /* dann drucken        */
        hor = 0;                                     /* Seiten nach rechts  */
          
        for (int x = 0; x <10; x++)    {             /* 10 Seiten maximal   */
              
                /* nach dieser Schleife ist hor das letzte Feld nach rechts,
                 *  das noch auf die Seite passt                            */
          for (int z = horalt; z < anzmessen; z ++)    {
            if ( x == 0)    {
              if (BigL.getTotalLeftWidth() + (BigL.getLabelDiff().x + BigL.getLabelSize().x)*(z + 1) > druckflaeche.x) {
                hor = z - 1;                   /* Anzahl Einträge pro Zeile */
                break;
              }
            }
            else    {
              if ((BigL.getLabelDiff().x + BigL.getLabelSize().x)*(z - horalt + 1) > druckflaeche.x)    {
                hor = z - 1;                   /* Anzahl Einträge pro Zeile */
                break;
              }
            }
            if (z == anzmessen - 1)
              hor = z;                         /* Anzahl Einträge pro Zeile */
          }
                                                     /* Seiten nach links   */
          ver = 0;
          for (int y = 0; y < 10; y++)    {          /* 10 Seiten maximal   */
                
                /* nach dieser Schleife ist hor das letzte Feld nach rechts,
                 *  das noch auf die Seite passt                            */
            for (int z = veralt; z < menge; z ++)    {
              if ( y == 0)  {
                if (BigL.getTotalUpHeight() + (BigL.getLabelDiff().y + BigL.getLabelSize().y)*(z + 1) > druckflaeche.y)    {
                  ver = z - 1;                   /* Anzahl Zeilen pro Blatt */
                  break;
                }
              }
              else    {
                if ((BigL.getLabelDiff().y + BigL.getLabelSize().y)*(z - veralt + 1) > druckflaeche.y) {
                  ver = z - 1;                   /* Anzahl Zeilen pro Blatt */
                  break;
                }
              }
              if (z == menge - 1)
                ver = z;                         /* Anzahl Zeilen pro Blatt */
            }
                            /* Ich befinde mich in der x und der y-Schleife */
                                                     /* Drucken             */
            Graphics printg = printj.getGraphics();
            BigL.print(printg, new Rectangle(horalt, veralt, hor - horalt + 1,
                                                      ver - veralt + 1));
            printg.dispose();
            veralt = ver;
                                                /* bis ganz unten gedruckt? */
            if (ver == menge - 1)
              break;
          }
            
          horalt = hor;
          veralt = 0;
                                               /* bis ganz rechts gedruckt? */
          if (hor == anzmessen -1)
            break;
        }
      }
      printj.end();
    }
    catch (Exception fehler)    {
      JOptionPane.showMessageDialog(this,
          "Beim Drucken ist folgender Fehler aufgetreten:" + lineSeparator +
          fehler.toString(), 
          "Fehler",
          JOptionPane.ERROR_MESSAGE);
      printj.end();
      return;
    }
  }
  
  /**
   * Text für Miniplan soll erstellt werden
   */
  /*========================================================================*/
  private void menuFertig_click(Object source, ActionEvent e, boolean clip)    {
  /*========================================================================*/
    String uber = new String();
    String wt = new String();
    timer_timer(true);                               /* Autosave starten    */
        
    try  {                                         /* Sicherheits try-catch */
      for (int x = 0; x < felder.length; x++)    {
        if (felder[x].Messe.equals(new MesseKalender(0)))
          break;
                                                     /* Ausgabe der Messe   */
        switch (felder[x].Messe.getDayOfWeek())    {
          case 0:
            wt = "So";
            break;
          case 1:
            wt = "Mo";
            break;
          case 2:
            wt = "Di";
            break;
          case 3:
            wt = "Mi";
            break;
          case 4:
            wt = "Do";
            break;
          case 5:
            wt = "Fr";
            break;
          case 6:
            wt = "Sa";
            break;
          }
         if (felder[x].Messe.getMinute() >= 10)
            uber = uber + lineSeparator + wt + ". " + felder[x].Messe.getDay()+ "." +
                          felder[x].Messe.getMonth() + ".\t" + felder[x].Messe.getHour() + ":" + 
                          felder[x].Messe.getMinute() + "\t";
        else
            uber = uber + lineSeparator + wt + ". " + felder[x].Messe.getDay()+ "." + felder[x].Messe.getMonth() + 
                          ".\t" + felder[x].Messe.getHour() + ":0" + felder[x].Messe.getMinute() + "\t";
            
                                               /* minies dahinter schreiben */
        ArrayList minilist = new ArrayList();
        String ubern = new String("");

        for (int y = 0; y < menge; y++)    {
          if (felder[x].Inf[y] == FeldInformationen.MINISTRIEREN_NORMAL)    {
            minilist.add(alle[y].Name); 
          }
        }
        ubern = sortPrintName(minilist);          /* Liste der Ministranten */
        uber = uber + ubern;
        
        minilist.clear();
        ubern = "";                     /* liste Ministranten für Weihrauch */             
        for (int y = 0; y < menge; y++)    {
          if (felder[x].Inf[y] == FeldInformationen.MINISTRIEREN_WEIHRAUCH) {
            uber = uber + lineSeparator + "\t\tWeihrauch: ";
            minilist.add(alle[y].Name);
            for (int z = y + 1; z < menge; z++)
              if (felder[x].Inf[z] == FeldInformationen.MINISTRIEREN_WEIHRAUCH)
                minilist.add(alle[z].Name);
              break;
          }
        }
        ubern = sortPrintName(minilist);          /* Liste der Ministranten */
        uber = uber + ubern; 
      }
      uber = uber.trim(); 
    }
    catch (Exception fehler)  {
      JOptionPane.showMessageDialog(this,
          "Formatieren der Daten zur Übergabe an die Zwischenablage fehlgeschlagen. Wegen:" + lineSeparator +
          fehler.toString(), 
          "Fehler", 
          JOptionPane.ERROR_MESSAGE);
      return;
    }
    try  {                                         /* Sicherheits try-catch */
            //Verwendet das Java Clipboard (und nicht das von MS), weil dieses keine Fehler am Ende liefert
      StringSelection ubergabe = new StringSelection(uber);
      java.awt.datatransfer.Clipboard SystemClipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
      SystemClipboard.setContents(ubergabe,ubergabe);
      if (clip != true){                            /* nur Drucken         */
    	try  {  
          BigL.printPage(uber, monatText);             /* Print über JDK 1.2  */
        }
        catch (Exception fehler) {
          JOptionPane.showMessageDialog(this,
              "Übergabe an den Drucker schlug fehl." + lineSeparator + 
              "Fehler:" + lineSeparator + 
              fehler.toString(), 
              "Fehler",
              JOptionPane.ERROR_MESSAGE);
        }
      }
    }
    catch (Exception fehler) {
      JOptionPane.showMessageDialog(this,
          "Übergabe an die Zwischenablage schlug fehl." + lineSeparator + 
          "Fehler:" + lineSeparator + 
          fehler.toString(), 
          "Fehler",
          JOptionPane.ERROR_MESSAGE);
    }
  }
    
  /**
   * Exportiert für jeden Ministranten eine ICS-Datei in ein ZIP-Archiv.
   */
  private void menuKalenderExport_click() {
    FileDialog exportDialog = new FileDialog(this, "Kalender als ZIP exportieren", FileDialog.SAVE);
    exportDialog.setDirectory(mypathstring);
    exportDialog.setFile("Ministranten-Kalender.zip");
    exportDialog.setVisible(true);

    String fileName = exportDialog.getFile();
    if (fileName == null)
      return;
    if (!fileName.toLowerCase(Locale.ROOT).endsWith(".zip"))
      fileName += ".zip";

    File selectedFile = new File(fileName);
    if (!selectedFile.isAbsolute() && exportDialog.getDirectory() != null)
      selectedFile = new File(exportDialog.getDirectory(), fileName);

    try (ZipOutputStream zip = new ZipOutputStream(new FileOutputStream(selectedFile))) {
      Set<String> usedEntryNames = new HashSet<String>();
      for (int ministrantIndex = 0; ministrantIndex < menge; ministrantIndex++) {
        String entryName = createCalendarFileName(alle[ministrantIndex].Name, usedEntryNames);
        zip.putNextEntry(new ZipEntry(entryName));
        zip.write(createIcsCalendar(ministrantIndex).getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
      }
    } catch (IOException fehler) {
      JOptionPane.showMessageDialog(this,
          "Der Kalender-Export konnte nicht erstellt werden." + lineSeparator +
          fehler.toString(),
          "Fehler",
          JOptionPane.ERROR_MESSAGE);
    }
  }

  private String createCalendarFileName(String name, Set<String> usedEntryNames) {
    String baseName = name.replaceAll("[\\\\/:*?\"<>|]", "_").trim();
    if (baseName.length() == 0)
      baseName = "Ministrant";

    String entryName = baseName + ".ics";
    int suffix = 2;
    while (!usedEntryNames.add(entryName))
      entryName = baseName + "-" + suffix++ + ".ics";
    return entryName;
  }

  private String createIcsCalendar(int ministrantIndex) {
    StringBuilder calendar = new StringBuilder();
    calendar.append("BEGIN:VCALENDAR\r\n");
    calendar.append("VERSION:2.0\r\n");
    calendar.append("PRODID:-//Miniplaner//Ministrantenkalender//DE\r\n");
    calendar.append("CALSCALE:GREGORIAN\r\n");

    for (int messenIndex = 0; messenIndex < felder.length; messenIndex++) {
      MesseKalender messe = felder[messenIndex].Messe;
      if (messe.equals(new MesseKalender(0)))
        break;
      if (felder[messenIndex].Inf[ministrantIndex] == FeldInformationen.MINISTRIEREN_POSSIBLE)
        continue;

      String start = formatIcsDate(messe);
      MesseKalender end = new MesseKalender(messe.getYear(), messe.getMonth(), messe.getDay(),
          messe.getHour(), messe.getMinute());
      end.cal.add(Calendar.HOUR_OF_DAY, 1);
      calendar.append("BEGIN:VEVENT\r\n");
      calendar.append("UID:miniplaner-").append(ministrantIndex).append("-")
          .append(messe.getTimeinMillis()).append("@miniplaner\r\n");
      calendar.append("DTSTAMP:").append(formatIcsUtcDate()).append("\r\n");
      calendar.append("DTSTART:").append(start).append("\r\n");
      calendar.append("DTEND:").append(formatIcsDate(end)).append("\r\n");
      calendar.append("SUMMARY:Ministrieren\r\n");
      if (!felder[messenIndex].Kommentar.trim().isEmpty())
        calendar.append("DESCRIPTION:")
            .append(escapeIcsText(felder[messenIndex].Kommentar))
            .append("\r\n");
      calendar.append("END:VEVENT\r\n");
    }

    calendar.append("END:VCALENDAR\r\n");
    return calendar.toString();
  }

  private String formatIcsDate(MesseKalender datum) {
    return String.format(Locale.ROOT, "%04d%02d%02dT%02d%02d00",
        datum.getYear(), datum.getMonth(), datum.getDay(),
        datum.getHour(), datum.getMinute());
  }

  private String formatIcsUtcDate() {
    GregorianCalendar now = new GregorianCalendar(TimeZone.getTimeZone("UTC"));
    return String.format(Locale.ROOT, "%04d%02d%02dT%02d%02d%02dZ",
        now.get(Calendar.YEAR), now.get(Calendar.MONTH) + 1, now.get(Calendar.DAY_OF_MONTH),
        now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), now.get(Calendar.SECOND));
  }

  private String escapeIcsText(String text) {
    return text.replace("\\", "\\\\")
        .replace(";", "\\;")
        .replace(",", "\\,")
        .replace("\r\n", "\\n")
        .replace("\n", "\\n")
        .replace("\r", "\\n");
  }

  /**
   * Schließen
   */
  /*========================================================================*/
  private void menuSchliessen_click(Object source, ActionEvent e)    {
  /*========================================================================*/
    Miniplaner_closing(true);
    this.setVisible(false);                          /* Fenster unsichtbar  */
    this.dispose();                          /* Windows Resources freigeben */ 
  }
    
  /**
   * Kalender soll aufgerufen werden
   */
  /*========================================================================*/
  private void menuMessen_click(Object source, ActionEvent e)    {
  /*========================================================================*/

    MesseKalender u_messen[] = new MesseKalender[felder.length];
    Point u_Viele[] = new Point[felder.length];
    String u_Kommentar[] = new String[felder.length];
                                         /* Aufruf und Übergabe einer Kopie */
    for (int x = 0; x < felder.length; x++)    {
      u_messen[x] = felder[x].Messe;
      u_Viele[x] = felder[x].Soll;
      u_Kommentar[x] = felder[x].Kommentar;
    }
        
    MessenKalender diaKalender = new MessenKalender(this, "Messenkalender");
    diaKalender.startKalender(u_messen, u_Viele, u_Kommentar);
    try {                                          /* Sicherheits try-catch */
      diaKalender.pack();                            /* Größe Kalender      */
//    diaKalender.setSize(aktSizeFramex / 2, aktSizeFramey);
      diaKalender.setVisible(true);
    }
    catch (Exception fehler) {
      JOptionPane.showMessageDialog(this,
          "Und zwar folgender:" + lineSeparator +
          "Fehler beim Anzeigen des Fensters, und zwar:" + lineSeparator +
          fehler.toString(),
          "Fehler",
          JOptionPane.ERROR_MESSAGE);
      return;
    }
                               /* Falls Benutzer Änderungen übernehmen will */
    if (diaKalender.getDialogResult() == true)    {
      try    {                                       /*Sicherheits try-catch */
        FelderAufbereitenMessen(diaKalender.t_messen, diaKalender.p_Viele,
                                diaKalender.p_Kommentar);
                                    /* Nach Datumsänderungen
                                     * gibt es kein zurück-Menüeintrag mehr */
        menuRuck.setEnabled(false);
        menuAlter.setEnabled(false);                 /* Sortierung gesperrt */
        menuMinistranten.setEnabled(false);  /* keine Änderung Ministranten */
        
        for (int x = 0; x < felder.length; x++) {
          felderRuck[x].Messe = felder[x].Messe;
          felderRuck[x].Soll = felder[x].Soll;
          felderRuck[x].Kommentar = felder[x].Kommentar;
          for (int y = 0; y < menge; y++) {
            felderRuck[x].kannMinie[y] = felder[x].kannMinie[y];
            felderRuck[x].Inf[y] = felder[x].Inf[y];
          }
        }
      }
      catch (Exception fehler)    {
        JOptionPane.showMessageDialog(this,
            "Fehler beim Übernehmen der Daten." + lineSeparator + 
            "Das, was angezeigt wird entspricht nicht zwingend dem was im Speicher ist, da nicht neu gezeichnet wurde, um Fehlerfortpflanzung zu vermeiden." + lineSeparator + 
            "Falls Sie es riskieren wollen, können Sie selbst aktualisieren, indem Sie die Größe dieses Fensters verändern." + lineSeparator + 
            "Fehler:" + lineSeparator +
            fehler.toString(),
            "Fehler",
            JOptionPane.ERROR_MESSAGE);
        return;
        }
      initLabelsMiniplaner();
      }
    }
      
  /** Man hat gerade die Messen geändert und es soll überprüft werden,
   *  wann die Minies können und ob Eintragungen existieren
   */
  /*========================================================================*/
  private void FelderAufbereitenMessen(MesseKalender t_messen[],
                                       Point p_Viele[], String p_Kommentar[])    {
  /*========================================================================*/
    FeldInformationen uberf[] = new FeldInformationen[felder.length];
    try  {                                         /* Sicherheits try-catch */
      for (int x  = 0; x < felder.length; x++)  {
        uberf[x] = new FeldInformationen();
        uberf[x].Messe = t_messen[x];
        uberf[x].Soll = p_Viele[x];
        uberf[x].Kommentar = p_Kommentar[x] == null ? "" : p_Kommentar[x];
      }
        
      for (int x = 0; x < felder.length; x++)     {
        if (uberf[x].Messe.equals(new MesseKalender(0)))
          break;
        for (int y = 0; y < felder.length; y++)    {
                                      /* es gab keine Daten über diesen Tag */
          if (felder[y].Messe.equals(new MesseKalender(0)))    {
            for (int z = 0; z < menge; z++)    {
              boolean kanna = true;
              for (int w = 0; w < alle[0].kannNicht.length; w++) {
                if (alle[z].kannNicht[w].equals(new MesseKalender(0)))
                  break;
                                 /* Wenn der Ministrant genau da nicht kann */
                if (alle[z].kannNicht[w].getDayOfWeek() == uberf[x].Messe.getDayOfWeek() &&
                    alle[z].kannNicht[w].getHour() == uberf[x].Messe.getHour()           && 
                    alle[z].kannNicht[w].getMinute() == uberf[x].Messe.getMinute() )    {
                  kanna = false;
                  break;
                }
              }
              uberf[x].kannMinie[z] = kanna;
            }
            break;           /* aus y-Schleife => zum nächsten Tag in uberf */
          }
                                           /* es gibt bereits Daten darüber */
          if (felder[y].Messe.equals(uberf[x].Messe))    {
            uberf[x].kannMinie = felder[y].kannMinie;
            uberf[x].Inf = felder[y].Inf;
            break;
          }
        }
      }
      for (int x = 0; x < felder.length; x++)
        felder[x] = uberf[x];
    }
             /* Der Fehler ist eher unwahrscheinlich bei der Übernahme
              * von uberf passiert, deshalb stehen noch dei alten Messen da */
    catch (Exception fehler)  { 
      JOptionPane.showMessageDialog(this,
          "Bei der Übernahme der Messen ist folgender Fehler passiert, " + lineSeparator + 
          "der die Übernahme verhindert hat:" + lineSeparator +
          fehler.toString(), 
          "Fehler", 
          JOptionPane.ERROR_MESSAGE);
    }
  }
    /**
     * MiniesBearbeiten soll aufgerufen werden
     */
  /*========================================================================*/
  private void menuMinistranten_click(Object source, ActionEvent e)    {
  /*========================================================================*/
	String text = e.getActionCommand();              /* Menu Name           */
    MiniesBearbeiten diaMiniesBearbeiten = new MiniesBearbeiten(this, "Minies Bearbeiten");
    diaMiniesBearbeiten.startMiniesBearbeiten(alle, menge, felder, text);
    try {                                          /* Sicherheits try-catch */
       diaMiniesBearbeiten.pack();                   /* Größe Dialog        */
//     diaMiniesBearbeiten.setSize(aktSizeFramex, aktSizeFramey);
      diaMiniesBearbeiten.setVisible(true);
    }
    catch (Exception fehler) {
      JOptionPane.showMessageDialog(this,
          "Und zwar folgender:" + lineSeparator +
          "Fehler beim Anzeigen des Fensters, und zwar:" + lineSeparator +
          fehler.toString(),
          "Fehler",
          JOptionPane.ERROR_MESSAGE);
      return;
    }
    boolean ret = diaMiniesBearbeiten.getDialogResult();
        
    try {                                          /* Sicherheits try-catch */
      menge = diaMiniesBearbeiten.u_menge;
      for (int x = 0; x < alle.length; x++)    {
        alle[x].Name = diaMiniesBearbeiten.u_alle[x].Name;
        alle[x].Geburtsdatum = diaMiniesBearbeiten.u_alle[x].Geburtsdatum;
        alle[x].kannNicht = diaMiniesBearbeiten.u_alle[x].kannNicht;
        alle[x].WeihFhk = diaMiniesBearbeiten.u_alle[x].WeihFhk;
      }
      for (int x = 0; x < felder.length; x++)    {
        if (felder[x].Messe.equals(new MesseKalender(0)))
          break;
        for (int y = 0; y < felder[x].kannMinie.length; y++)    {
          felder[x].kannMinie[y] = diaMiniesBearbeiten.u_felder[x].kannMinie[y];
          felder[x].Inf[y] = diaMiniesBearbeiten.u_felder[x].Inf[y];
        }
      }
            /* Nach Änderung der Ministranten gibt es kein zurück-Menüeintrag mehr */
      menuRuck.setEnabled(false);
      for (int x = 0; x < felder.length; x++)
        for (int y = 0; y < menge; y++)        {
          felderRuck[x].kannMinie[y] = felder[x].kannMinie[y];
          felderRuck[x].Inf[y] = felder[x].Inf[y];
        }
    }
    catch (Exception fehler) {
      JOptionPane.showMessageDialog(this,
          "Die eingegebenen Daten konnten nicht oder nur zum Teil übernommen werden. " + lineSeparator +
          "Aufgrund der Gefahr, dass einige Daten fehlerhaft sein könnten, wurde zunächst nicht neu gezeichnet," + lineSeparator + 
          "so dass das, was zu sehen ist nicht unbedingt dem entspricht, was im Speicher steht." + lineSeparator + 
          "Wenn Sie aktualisiern wollen, verändern Sie einfach die Größe dieses Fensters." + lineSeparator +
          fehler.toString(), 
          "Fehler", 
          JOptionPane.ERROR_MESSAGE);
      return;
    }
    initLabelsMiniplaner();
  }
  /**
   * Standard-Fenster aufrufen
   */
  /*========================================================================*/
  private void menuStandardMessen_click(Object source, ActionEvent e)    {
  /*========================================================================*/
	String text = e.getActionCommand();              /* Menu Name           */
	String texth = text.substring(1);                /* Name ohne Blank     */
    StandardMessen diaStandardMessen = new StandardMessen(this, "Standard-Messen");
    diaStandardMessen.startStandardMessen(texth);
    try {                                          /* Sicherheits try-catch */
      diaStandardMessen.pack();                        /* Größe Dialog        */
//    diaStandardMessen.setSize((aktSizeFramex / 2), ((aktSizeFramey * 3) / 4));
      diaStandardMessen.setVisible(true);
    }
    catch (Exception fehler) {
      JOptionPane.showMessageDialog(this,
          "Und zwar folgender:" + lineSeparator +
          "Fehler beim Anzeigen des Fensters, und zwar:" + lineSeparator +
          fehler.toString(),
          "Fehler",
          JOptionPane.ERROR_MESSAGE);
      return;
    }
  }    
   /**
   * Ansicht ändern
  */
  /*========================================================================*/
  private void menuAnsicht_click(Object source, ActionEvent e)    {
  /*========================================================================*/

    Ansicht diaAnsicht = new Ansicht(this, "1. Ansicht");
    diaAnsicht.startAnsicht();
    try {
      diaAnsicht.pack();                             /* Größe Dialog        */
//    diaAnsicht.setSize(aktSizeFramex, aktSizeFramey);
      diaAnsicht.setVisible(true);
    }
    catch (Exception fehler){
      JOptionPane.showMessageDialog(this,
          "Fehler beim Anzeigen des Fensters, und zwar:" + lineSeparator +
          fehler.toString(), 
          "Fehler",
          JOptionPane.ERROR_MESSAGE);
      return;
    }
    boolean ret = diaAnsicht.getDialogResult();
    if (ret == true) {                           /* Ansicht Daten verändert */
      try  {                                     /* Sicherheits try-catch   */
        BigL.setSizes(diaAnsicht.getSchriftart(),
                      diaAnsicht.getSchriftgroesse(),
                      diaAnsicht.getFeldbreite(),
                      diaAnsicht.getFeldhoehe(),
                      diaAnsicht.getBreiteabstand(),
                      diaAnsicht.getHoeheabstand(),
                      diaAnsicht.getNamensfeldbreite(),
                      diaAnsicht.getMessenfeldbreite());
      }
      catch (Exception fehler)        {
        JOptionPane.showMessageDialog(this,
            "Die eingegebenen Daten wurden nicht korrekt übernommen. " + lineSeparator + 
             "Es wird empfohlen nochmals das Fenster Ansicht zu öffnen" + lineSeparator + 
             fehler.toString(), 
             "Fehler", 
             JOptionPane.ERROR_MESSAGE);
         return;
      }
    }
  }

      /**
     * Rückgängig
     */
  /*========================================================================*/
  private void menuRuck_click(Object source, ActionEvent e)    {
  /*========================================================================*/
    try {                                           /* Sicherheits try-catch*/
      menuRuck.setEnabled(false);
      for (int x = 0; x < felder.length; x++)    {
        felder[x].Marker = felderRuck[x].Marker;
        felder[x].Kommentar = felderRuck[x].Kommentar;
        for (int y = 0; y < menge; y++)    {
          felder[x].kannMinie[y] = felderRuck[x].kannMinie[y];
          felder[x].Inf[y] = felderRuck[x].Inf[y];
        }
      }
    }
    catch (Exception fehler)    {
      JOptionPane.showMessageDialog(this,
          "Es war nicht möglich, die vorherigen Einstellungen wieder herzukriegen. " + lineSeparator + 
          "Es ist nicht klar, ob die angezeigten Daten mit denen im Speicher übereinstimmen. " + lineSeparator + 
          "Es wurde nämlich nicht neu gezeichnet, um evtl. fehlerhafte Daten daran zu hindern, weiteren Unfug zu treiben. " + lineSeparator + 
          "Falls Sie dennoch neu zeichnen lassen wollen, verändern Sie einfach die Größe dieses Fensters." + lineSeparator +
          fehler.toString(),
          "Fehler", 
          JOptionPane.ERROR_MESSAGE);
      return;
    }
    initLabelsMiniplaner();
  }
  
      /**
     * Hilfe
     */
  /*========================================================================*/
  private void menuHilfe_click(Object source, ActionEvent e)    {
  /*========================================================================*/
    int optionPane [] = {
                         JOptionPane.INFORMATION_MESSAGE,
                         JOptionPane.ERROR_MESSAGE,
                         JOptionPane.QUESTION_MESSAGE,
                         JOptionPane.WARNING_MESSAGE,
                         JOptionPane.ERROR_MESSAGE,
                        };
    try {                                          /* Sicherheits try-catch */
      if (Math.random() < 0.9)
        JOptionPane.showMessageDialog(this,
            "Wer glaubt, hier Informationen zu finden irrt:" + lineSeparator + 
            "Miniplaner Version " + VERSION + " [MP" + VERSION + "]" + lineSeparator + "" +
            "Copyright 27.12.2007 - 30.4.2012 Cristoforo Simonetto" + lineSeparator + 
            "All Rights Reserved" + lineSeparator + 
            "Licensed under EU Patent No. 123 456 789 0 and foreign counterparts." + lineSeparator + 
            "usw. usf. etc. u.a.",
            "Möchtegernhilfe",
            JOptionPane.INFORMATION_MESSAGE);
      else {                                                /* Spasseinlage */
        int knopf = 0;
        int icon = 0;
        String text = "Drück mich!";
        int opt = 0;
        for (int x = 0; x < (Math.random()*20); x++)    {
                    //0 -5 mit Knöpfen
                    //16,32,48,64 mit icon
          knopf = (int) (Math.random()* 5);
          icon = ((int) (Math.random()* 4)) * 16;
          opt = (knopf + icon) % optionPane.length;
//          MessageBox.show(text,"Juchhee",knopf | icon);
          JOptionPane.showMessageDialog(this,
              text,
              "Juchhee",
              optionPane[opt]);
          text = text + lineSeparator + "fester!";
        }
        JOptionPane.showMessageDialog(this,
          "Endlich geschafft.",
          "Juchhei",
          JOptionPane.INFORMATION_MESSAGE);
      }
    }
    catch (Exception fehler)        {
      JOptionPane.showMessageDialog(this,
          "Mmh..." + lineSeparator + 
          "Nein!!",
          "Fehler",
          JOptionPane.INFORMATION_MESSAGE);
    }
                                                     /* Test Graphics !!    */
/*
         {
      Graphics g = getGraphics();
      int i = 0;
 
      g.drawRect(50,350,10,10);
      i ++;
      i = 1 +2;
      
      int maxX=getSize().width-getInsets().left-getInsets().right;
      int maxY=getSize().height-getInsets().top-getInsets().bottom;
      int maxXwidth = getSize().width;
      int maxXleft = getInsets().left;
      int maxXright = getInsets().right;
      int maxYheight = getSize().height;
      int maxYtop = getInsets().top;
      int maxYbottom = getInsets().bottom;
      String txt = new String("Die Client-Area ist "+ maxX + "*" + maxY + " Pixel groß");
         
 //                   " das Bild besteht aus " + maxXwidth + "*" + maxYheight + 
//                    " Pixel davon Rand für top=" + maxYtop + " bottom="+ maxYbottom +
//                    " left=" + maxXleft + " right=" + maxXright);

      FontMetrics fm = g.getFontMetrics();
      int slen = fm.stringWidth(txt);
      int basisXline = getInsets().left + 30;  // Text-Koordinaten x,y   
      int basisYline = getInsets().top + 30;
      int x1 = getLocation().x;
      int x1X = getLocation().x+ getX();
      int y1 = getLocation().y;
      int y1Y = getLocation().y + getY();
      int xx = 0;

      g.drawString(txt,
                   x1 + 10,   //basisXline,  
                   y1 + 40);   // basisYline /
     }

 
      g.drawRect(70,350,10,10);
      Rectangle bounds = new Rectangle(getLocation().x, getLocation().y, x1X, y1Y);
      String txt1 = new String("Rectangle("+  getLocation().x + "," + getLocation().y + "," + 
                      x1X + "," + y1Y + ")");
           g.drawString(txt1,
                   x1X,   //basisXline,  
                   y1Y);   // basisYline 
 */

  }
 
    /**
     * Das MenuItem mit dem ausgwählt werden kann, nach welchem Kriterium
     * Normal/ nur Weihrauch/ohne Weihrauch BigL links und oben gefärbt werden soll
     */
  /*========================================================================*/
  private void menuFarbe_click(Object source, ActionEvent e)    {
  /*========================================================================*/
    try  {                                         /* Sicherheits try-catch */
      int antw = JOptionPane.showConfirmDialog(this,
                     "Hier können Sie einstellen, ob bei der Färbung der oberen Felder, " + lineSeparator + 
                     "die anzeigen, ob bereits genügend Ministranten eingeteilt sind, " + lineSeparator + 
                     "sowie bei der Färbung der linken Felder, die anzeigen, wie oft jemand eingeteilt ist, " + lineSeparator + 
                     "alle Ministranten berücksichtigt werden sollen (Farbe normal), oder aber nur die, " + lineSeparator + 
                     "die zum Weihrauch eingeteilt sind (nur Weihrauch) bzw. die anderen (ohne Weihrauch)." + lineSeparator + 
                     "Wünschen Sie, dass nur die Ministranten mit Weihrauch berücksichtigt werden, so drücken Sie auf \"Ja\", " + lineSeparator + 
                     "wollen Sie nur die anderen berücksichtigen, drücken Sie auf \"Nein\". " + lineSeparator + 
                     "Möchten Sie dagegen, dass beide für die Färbung relevant ist, so drücken Sie auf \"Abbrechen\".",
                     "Färbung ändern",
                        JOptionPane.YES_NO_CANCEL_OPTION);
      if (antw == DialogResult.YES)
        menuFarbe.setText("nur Weihrauch");
      else if (antw == DialogResult.NO)
        menuFarbe.setText("ohne Weihrauch");
      else if (antw == DialogResult.CANCEL)
        menuFarbe.setText("Farbe normal");
            
      initLabelsMiniplaner();
    }
    catch (Exception fehler)    {
      JOptionPane.showMessageDialog(this,
          "Es ist ein Fehler aufgetreten. " + lineSeparator + 
          "Ihre Einstellung wurde wahrscheinlich nicht übernommen.",
          "Fehler",
          JOptionPane.ERROR_MESSAGE);
      return;
    }
  }

    /**
     * automatische Zwischenabspeicherung
     */
  /*========================================================================*/
  private void menuAutosave_click(Object source, ActionEvent e)    {
  /*========================================================================*/
    try  {                                         /* Sicherheits try-catch */
      int x = 2;
      for (;;)    {
                  /* showConfirmDialog-System zur Einsparung eines Fensters */
        int m = JOptionPane.showConfirmDialog(this,
                   "Hallo!" + lineSeparator + 
                   "Sie wollen also automatisch zwischenabspeichern?" + lineSeparator + 
                   "Wenn Sie mit einem Speicherintervall von " + x + " Minuten zufrieden sind, so drücken Sie auf \"Ja\", " + lineSeparator + 
                   "wünschen Sie dagegen ein größeres Intervall, so drücken Sie \"Nein\"; " + lineSeparator + 
                   "wollen Sie gar nicht zwischenabspeichern lassen, so drücken Sie auf \"Abbrechen\"!",
                   "Eigenartige Methode",
                 JOptionPane.YES_NO_CANCEL_OPTION);
                                           /* richtige Zeiteinheit erreicht */
        if (m == DialogResult.YES)
          break;
                                                  /* will gar kein Autosave */
        else if (m == DialogResult.CANCEL)  {
          timer.stop();
          menuAutosave.setState(false);
          return;
        }
                                      /* erhöhen des Intervalls             */
        if (x < 20000)                /*sonst kein int mehr nach *2*60*1000 */
          x = 2*x - 1;
      }
                                           /* richtige Zeiteinheit erreicht */
      menuAutosave.setState(true);
      timer.setInterval(x*1000*60);        /* in milliSekunden              */
                   /* heißt nicht, dass er zum ersten Mal speichern würde:  */
      timer.start(); 
      timer_timer(false);                 /* nur Dialog für Datei bestimmen */ 
      JOptionPane.showMessageDialog(this,
          "Die Sicherungsdatei lautet: \"" + openFileDialog.getFile() + "\"" + lineSeparator + 
          "Öffnen Sie also diese Datei, wenn der PC Ihnen mal abstürzen sollte.",
          "Erfolg!",
          JOptionPane.INFORMATION_MESSAGE);
     }
     catch (Exception fehler) {
        JOptionPane.showMessageDialog(this,
            "Fehler aufgetreten.Autosave ist deshalb nicht aktiviert." + lineSeparator +
            fehler.toString(),
            "Fehler",
            JOptionPane.INFORMATION_MESSAGE);
        timer.stop();
    }
  }
    /**
     * automatische Zwischenabspeicherung
     */
  /*========================================================================*/
  private void menuAlter_click(Object source, ActionEvent e)    {
  /*========================================================================*/
    boolean alt = menuAlter.getState();
    boolean altOn =  getAlterOn();
    boolean sort = false;
    if (alt) {               /* Auflisten der Minis nach Alter einschalten*/
      if (altOn == false)
        sort = sortAlter(alle, menge);
      menuAlter.setState(true);
      alter = true;
      if (sort == false) {
        JOptionPane.showMessageDialog(this,
            "Fehler bei der Bearbeitung" + lineSeparator +
            "Sortierung nach Alter fehlerhaft",
            "Großes Problem",
            JOptionPane.INFORMATION_MESSAGE);
      }
    }
    else {                     /* Auflisten der Minis nach Alter ausschalten*/
      if (altOn == true)
        sort = sortAlphabet(alle, menge);
      menuAlter.setState(false);
      alter = false;
      if (sort == false) {
        JOptionPane.showMessageDialog(this,
            "Fehler bei der Bearbeitung" + lineSeparator +
            "Sortierung nach Alphabet fehlerhaft",
            "Großes Problem",
            JOptionPane.INFORMATION_MESSAGE);
      }
    }
    initLabelsMiniplaner();
  }
  /**
   * Autosave-Timer-ausgelöst
   * @param <code>start<code/> true, Datei-Eingabe (falls nötig) + Zeit-Ablauf kontrolle
   *                           false, nur Datei-Eingabe (falls nötig)
   */
  /*========================================================================*/
  public void timer_timer(boolean start)    {
  /*========================================================================*/
    if (menuAutosave.getState() != true)
      return;
    try  {                                          /*Sicherheits try-catch */
      boolean saveFile = false;             /* FileDialog "Speichern unter" */
//      if (openFileDialog != null) {
//        String title = openFileDialog.getTitle();    /* FileDialog Title    */
//        if ((title.equals("Speichern unter"))   &&
//            (openFileDialog.getMode() == FileDialog.SAVE)) {
//          saveFile = true;                           /* FileDialog vorhanden*/
//        }
//      }
      if (saveFile != true) {
        openFileDialog = new FileDialog(this, "Speichern unter", FileDialog.SAVE);
        openFileDialog.setDirectory(mypathstring);
        openFileDialog.setFile(new File(save3).getName());
//        openFileDialog.pack();
//        openFileDialog.setVisible(true);
      }
      if ((start)              &&                    /* Zeit überprüfen     */ 
          (timer.isElapsedTime())) {                 /* Timer abgelaufen    */
        openFileDialog_fileOk();                     /* Daten -> Datei      */
        timer.start();                               /* Timer neu starten   */
      }
    }
    catch (Exception fehler)  {
      JOptionPane.showMessageDialog(this,
          "Fehler beim Versuch automatisch zwischenabzuspeichern.",
          "Fehler",
          JOptionPane.INFORMATION_MESSAGE);
    }
  }
  
  /*========================================================================*/
  public boolean Miniplaner_closing(boolean abfrage)    {
  /*========================================================================*/
	String datenkette = null;
	
    if (abfrage == true) {
    	                                        /* Einstellungen geändert ? */
      datenkette = createEinstellungXml(false);
      if (datenkette == null)
    	return (false);                     /* Einstellungen nicht geändert */
      
      int x = JOptionPane.showConfirmDialog(this,
                "Beenden mit Sicherung der Einstellungen ?",
                "Abfrage",
                 JOptionPane.YES_NO_OPTION);
      if (x == DialogResult.NO)
        return (false);
    }
                                              /* es soll geschlossen werden */
    try    {             /* kombinierte sicherheit und DataOutput try-catch */
      if (datenkette == null)	
        datenkette = createEinstellungXml(true);

                                                     /* Speichern           */
      Utf8TextFiles.write(mypathstring + save4, datenkette);
    }
    catch (Exception fehler)  {  /* Sicherheitshalber alle Fehler abfangen*/
      JOptionPane.showMessageDialog(this,
          "Fehler beim Abspeichern der Einstellungen. " + lineSeparator + 
          "Überprüfen Sie das nächste Mal insbesondere, ob die Einstellung von Autosave noch richtig ist." + lineSeparator +
          fehler.toString(),
          "Problem vorhanden",
          JOptionPane.INFORMATION_MESSAGE);
      return (true);
    }

    return (true);    
  }

  /**
   *  Monat + Jahr Auswahl bei der Messe-Kalender
   */
  /*========================================================================*/
  public void setMonatText(String monat)    {
  /*========================================================================*/
    monatText = monat;
  }
  
  /**
   * Bearbeitung für das Clicken in BigL
   * @param Point mouse Koordinaten beim Klick
   *               in  Table: x = columnIndex   (Messen)
   *                          y = RowIndex      (Ministranten)
   * @param int button : BUTTON1 LEFT 
   *                     BUTTON3 RIGHT 
   */
  /*========================================================================*/    
  public void BigL_mouseMove(Point mouse, int button)    {
  /*========================================================================*/
    Point mausgrad = new Point((mouse.x), mouse.y);

    try  {                                         /* Sicherheits try-catch */
     if ((mausgrad.x >= 0)            &&
         (mausgrad.y >= 0)            &&
         (mausgrad.x < felder.length) &&
         (mausgrad.y < menge))    {
      String wt = new String();
      switch (felder[mausgrad.x].Messe.getDayOfWeek())    {
        case 0:
          wt = "So";
          break;
        case 1:
          wt = "Mo";
          break;
        case 2:
          wt = "Di";
          break;
        case 3:
          wt = "Mi";
          break;
        case 4:
          wt = "Do";
          break;
        case 5:
          wt = "Fr";
          break;
        case 6:
          wt = "Sa";
          break;
      }
      wt = wt + ", " + felder[mausgrad.x].Messe.getDay() + "." + felder[mausgrad.x].Messe.getMonth() + ". " + felder[mausgrad.x].Messe.getHour() + ":";
      if (felder[mausgrad.x].Messe.getMinute() < 10)
        wt = wt + "0";
        wt = wt + felder[mausgrad.x].Messe.getMinute()+ " Uhr" + lineSeparator + alle[mausgrad.y].Name;
        BigL.setTextRect(wt);
      }
      else
        BigL.setTextRect("");
    }
    catch (Exception fehler) {
      JOptionPane.showMessageDialog(this,
          "Die Ortsanzeige links oben konnte nicht angezeigt werden, wegwn:" + lineSeparator +
          fehler.toString(), 
          "Fehler",
          JOptionPane.INFORMATION_MESSAGE);
      return;
    }
  }
  /** Bearbeitung für das Clicken im Überschrift
   * @param Point mouse Koordinaten beim Klick
   *               in  Table: x = columnIndex
   *                          y = RowIndex  ( - 1)
   * @param int button : ohne Bedeutung
  /*========================================================================*/
  public void BigL_mouseDown (Point mouse, int button)    {
  /*========================================================================*/

    try  {                                         /* Sicherheits try-catch */
      Maus.x = mouse.x;
      Maus.y = mouse.y;
    }
    catch (Exception fehler)    {
      JOptionPane.showMessageDialog(this,
           "Fehler beim Feststellen, wo die Maus gedrückt wurde. Dieser Fehler ist zwar sehr suspekt, aber folgenlos." + lineSeparator + 
           "Fehler:" + lineSeparator +
           fehler.toString(), 
           "Fehler",
           JOptionPane.INFORMATION_MESSAGE);
      Maus.x = -1;
      Maus.y = -1;
      return;
    }
  }

  /**
   * Bearbeitung für das Clicken in BigL
   * @param Point mouse Koordinaten beim Klick
   *               in  Table: x = columnIndex
   *                          y = RowIndex 
   * @param int button : BUTTON1 LEFT 
   *                     BUTTON3 RIGHT 
   */
  /*========================================================================*/
  public void BigL_mouseUp(Point mouse, int button)    {
  /*========================================================================*/
    int x1 = 0, x2 = 0, y1 = 0, y2 = 0;
        
    try  {                                         /* Sicherheits try-catch */
                                        /* Falls links auf die Namen oder
                                         * das Ansichtfenster geclickt wurde
                                         * soll gar nichts passiern         */
      if (Maus.x == -1 && mouse.x == -1)
        return;
    }
    catch (Exception fehler)        {
      JOptionPane.showMessageDialog(this,
          "Es konnte nicht festgestellt werden, in welches Feld geklickt worden ist, da folgender Fehler auftrat:" + lineSeparator +
          fehler.toString(), 
           "Fehler",
           JOptionPane.ERROR_MESSAGE);
      return;
    }
    try  {                                         /* Sicherheits try-catch */
      for (int x = 0; x < felder.length; x++) { /* rückgängig aktualisieren */
        if (felder[x].Messe.equals(new MesseKalender(0)))
          break;
        felderRuck[x].Messe = felder[x].Messe;
        felderRuck[x].Marker = felder[x].Marker;
        felderRuck[x].Kommentar = felder[x].Kommentar;
        for (int y = 0; y < menge; y++) {            /* alle Ministranten   */
          felderRuck[x].kannMinie[y] = felder[x].kannMinie[y];
          felderRuck[x].Inf[y] = felder[x].Inf[y];
        }
      }
    }
    catch (Exception fehler){
      int frag = JOptionPane.showConfirmDialog(this,
                     "Es war nicht möglich, zu aktualisieren, was erscheint, wenn Sie auf Rückgängig drücken." + lineSeparator + 
                     "Fehler:" + lineSeparator + 
                     fehler.toString() + lineSeparator + 
                     "Soll dennoch versucht werden, die gerade versuchten Eintragungen zu machen? (Nicht empfohlen, da sich der Fehler wahrscheinlich wiederholt)",
                     "Fehler", 
                     JOptionPane.YES_NO_OPTION);
      menuRuck.setEnabled(false);
      if (frag == DialogResult.NO)
        return;
    }
        
    try  {                                          /*Sicherheits try-catch */
      x1 = Maus.x;                                   /* Column alt          */
      y1 = Maus.y;                                   /* Row Ministrant alt  */
      x2 = mouse.x;                                  /* akt. Column Messe   */
      y2 = mouse.y;                                  /* akt. Row Ministrant */
      if (x1 < 0)
        x1 = 0;                                      
      if (x2 < 0)
        x2 = 0;                                      /* Column 0            */
                      //Es wurde bloß in den oberen Bereich geclickt um ein
                      //vertikalen Strich zu erzeugen
      if ((y1 == - 1) &&                             /* Row Ministrant alt  */
          (y2 == - 1 ))    {                         /* akt. Row Ministrant */
        if (felder[x1].Marker == false)
          for (int x = Math.min(x1,x2); x <= Math.max(x1,x2); x++)
            felder[x].Marker = true;                   /* true = Color.PINK */
        else
          for (int x = Math.min(x1,x2); x <= Math.max(x1,x2); x++)
            felder[x].Marker = false;
        initLabelsMiniplaner();
        menuRuck.setEnabled(true);
        return;
      }
                         /* normales Clicken mitten in die kleinen Kästchen */
      if (y1 < 0)
        y1 = 0;
      if (y2 < 0)
        y2 = 0;
/*      
      {
          System.out.println("BigL_mouseUp:(x1,x2)=("+x1+","+x2+ ") (y1,y2)=("+ y1+","+y2+") "+ 
                  " absx=" + Math.abs(x1 - x2)+ " absy="+Math.abs(y1 - y2)+
                  " minx="+Math.min(x1,x2)+" maxx="+Math.max(x1,x2)+" miny="+Math.min(y1,y2)+" maxy="+Math.max(y1,y2));
      }
*/      
      String infelder[][] = new String[Math.abs(x1 - x2) + 1][Math.abs(y1 - y2) + 1];
      Color auffelder[][] = new Color[Math.abs(x1 - x2) + 1][Math.abs(y1 - y2) + 1];

      if (button == MouseEvent.BUTTON1)  {           /* MouseButton.LEFT    */
                               /* für Messe x1, Feld-Ministrant y1 noch leer*/
        if (felder[x1].Inf[y1] == FeldInformationen.MINISTRIEREN_POSSIBLE)
                                                     /* Column Messe von bis*/
          for (int x = Math.min(x1,x2); x <= Math.max(x1,x2); x++)
                                                   /* Row Ministrant von bis*/
            for (int y = Math.min(y1,y2); y <= Math.max(y1,y2);y++)    {
                                      /* Ministrant kann Messe ministrieren */
              if (felder[x].kannMinie[y]) {
                infelder[x - Math.min(x1,x2)][y - Math.min(y1,y2)] = "X";
                felder[x].Inf[y] = FeldInformationen.MINISTRIEREN_NORMAL;
                auffelder[x - Math.min(x1,x2)][y - Math.min(y1,y2)] = Color.WHITE;
              }
              else    {           /* Ministrant kann Messe nicht ministrieren */
                infelder[x - Math.min(x1,x2)][y - Math.min(y1,y2)] = "";
                auffelder[x - Math.min(x1,x2)][y - Math.min(y1,y2)] = Color.GRAY;
              }
            }
                           /* nur ein Feld angeklickt => Möglichkeit fürs w */
                          /* für Messe x1, Feld-Ministrant y1 mit "X" belegt*/
        else if ((felder[x1].Inf[y1] == FeldInformationen.MINISTRIEREN_NORMAL) &&
                 (x1 == x2)                                                    &&
                 (y1 == y2))    {
          if (alle[y1].WeihFhk)    {
            infelder[0][0] = "W";
            felder[x1].Inf[y1] = FeldInformationen.MINISTRIEREN_WEIHRAUCH;
            auffelder[0][0] = Color.WHITE;
          }
          else    {
            infelder[0][0] = "";
            felder[x1].Inf[y1] = FeldInformationen.MINISTRIEREN_POSSIBLE;
            auffelder[0][0] = Color.WHITE;
          }
        }
          /* Weitere Linksklicks löschen vorhandene Zuweisungen. */
        else
          for (int x = Math.min(x1,x2); x <= Math.max(x1,x2); x++)
            for (int y = Math.min(y1,y2); y <= Math.max(y1,y2); y++)  {
              infelder[x - Math.min(x1,x2)][y - Math.min(y1,y2)] = "";
              felder[x].Inf[y] = FeldInformationen.MINISTRIEREN_POSSIBLE;
              if (felder[x].kannMinie[y] == true)
                auffelder[x - Math.min(x1,x2)][y - Math.min(y1,y2)] = Color.WHITE;
              else
                auffelder[x - Math.min(x1,x2)][y - Math.min(y1,y2)] = Color.GRAY;
            }
      }
      else if (button == MouseEvent.BUTTON3) {       /* MouseButton.RIGHT   */
        if (felder[x1].kannMinie[y1])    {
          for (int x = Math.min(x1,x2); x <= Math.max(x1,x2); x++)
            for (int y = Math.min(y1,y2); y <= Math.max(y1,y2); y++)  {
              infelder[x - Math.min(x1,x2)][y - Math.min(y1,y2)] = "";
              auffelder[x - Math.min(x1,x2)][y - Math.min(y1,y2)] = Color.GRAY;
              felder[x].kannMinie[y] = false;
              felder[x].Inf[y] = FeldInformationen.MINISTRIEREN_POSSIBLE;
            }
        }
        else
          for (int x = Math.min(x1,x2); x <= Math.max(x1,x2);x++)
            for (int y = Math.min(y1,y2); y <= Math.max(y1,y2);y++)    {
              infelder[x - Math.min(x1,x2)][y - Math.min(y1,y2)] = "";
              auffelder[x - Math.min(x1,x2)][y - Math.min(y1,y2)] = Color.WHITE;
              felder[x].kannMinie[y] = true;
            }
      }
        
                        /* Felder links und oben müssen aktualisiert werden */
      String zaehlfelderoben[] = new String[infelder.length];
      String zaehlfelderlinks[] = new String[infelder[0].length];
      Color zaehlfarbeoben[] = new Color[infelder.length];
      Color zaehlfarbelinks[] = new Color[infelder[0].length];
      
      for (int x = Math.min(x1,x2); x <= Math.max(x1,x2); x++)    {
        int a = 0, b= 0;
        for (int y = 0; y < menge; y++)    {
          if (felder[x].Inf[y] == FeldInformationen.MINISTRIEREN_NORMAL)
            a++;
          else if (felder[x].Inf[y] == FeldInformationen.MINISTRIEREN_WEIHRAUCH)
            b++;
        }
        zaehlfelderoben[x - Math.min(x1,x2)] = a + lineSeparator + "W" + b;
                                  /* Grün = Ok; Rot = ungleich dem Sollwert */
        if ((menuFarbe.getText().equals("Farbe normal") && a == felder[x].Soll.x && b == felder[x].Soll.y) ||
            (menuFarbe.getText().equals("nur Weihrauch") && b == felder[x].Soll.y)                         ||
            (menuFarbe.getText().equals("ohne Weihrauch") && a == felder[x].Soll.x))
          zaehlfarbeoben[x- Math.min(x1,x2)] = Color.GREEN;
        else if (menuFarbe.getText().equals("Farbe normal") &&
                 a + b > felder[x].Soll.x + felder[x].Soll.y)
          zaehlfarbeoben[x- Math.min(x1,x2)] = new Color(0, 100, 0);
        else if (menuFarbe.getText().equals("Farbe normal") &&
                 a + b >= 2 &&
                 a + b == felder[x].Soll.x + felder[x].Soll.y - 1)
          zaehlfarbeoben[x- Math.min(x1,x2)] = Color.ORANGE;
        else
          zaehlfarbeoben[x- Math.min(x1,x2)] = Color.RED;
      }    
      for (int y = Math.min(y1,y2); y <= Math.max(y1,y2); y++)    {
        int a = 0, b= 0;
        for (int x = 0; x < felder.length; x++) {
          if (felder[x].Inf[y] == FeldInformationen.MINISTRIEREN_NORMAL)
            a++;
          else if (felder[x].Inf[y] == FeldInformationen.MINISTRIEREN_WEIHRAUCH)
            b++;
        }
        zaehlfelderlinks[y - Math.min(y1,y2)] = a + " W" + b;
                                          /* Achtung: Farbreihenfolge muss
                                           *  mit initLabels übereinstimmen */
        if ((menuFarbe.getText().equals("Farbe normal") && a+b == 0) ||
            (menuFarbe.getText().equals("nur Weihrauch") && b == 0)  ||
            (menuFarbe.getText().equals("ohne Weihrauch") && a == 0))
          zaehlfarbelinks[y - Math.min(y1,y2)] = Color.WHITE;
        else if ((menuFarbe.getText().equals("Farbe normal") && a + b == 1) ||
                 (menuFarbe.getText().equals("nur Weihrauch") && b == 1)    ||
                 (menuFarbe.getText().equals("ohne Weihrauch") && a == 1))
          zaehlfarbelinks[y - Math.min(y1,y2)] = Color.lightGray;
        else if ((menuFarbe.getText().equals("Farbe normal") && a + b == 2) ||
                 (menuFarbe.getText().equals("nur Weihrauch") && b == 2)    ||
                 (menuFarbe.getText().equals("ohne Weihrauch") && a == 2))
          zaehlfarbelinks[y - Math.min(y1,y2)] = Color.GREEN;
        else if ((menuFarbe.getText().equals("Farbe normal") && a + b == 3) ||
                 (menuFarbe.getText().equals("nur Weihrauch") && b == 3)    ||
                 (menuFarbe.getText().equals("ohne Weihrauch") && a == 3))
          zaehlfarbelinks[y - Math.min(y1,y2)] = Color.YELLOW;
        else if ((menuFarbe.getText().equals("Farbe normal") && a + b == 4) ||
                 (menuFarbe.getText().equals("nur Weihrauch") && b == 4)    ||
                 (menuFarbe.getText().equals("ohne Weihrauch") && a == 4))
          zaehlfarbelinks[y - Math.min(y1,y2)] = Color.ORANGE;
        else if ((menuFarbe.getText().equals("Farbe normal") && a + b == 5) ||
                 (menuFarbe.getText().equals("nur Weihrauch") && b == 5)    ||
                 (menuFarbe.getText().equals("ohne Weihrauch") && a == 5))
          zaehlfarbelinks[y - Math.min(y1,y2)] = Color.RED;
        else if ((menuFarbe.getText().equals("Farbe normal") && a + b == 6) || 
                 (menuFarbe.getText().equals("nur Weihrauch") && b == 6)    ||
                 (menuFarbe.getText().equals("ohne Weihrauch") && a == 6))
          zaehlfarbelinks[y - Math.min(y1,y2)] = Color.MAGENTA;
        else
          zaehlfarbelinks[y - Math.min(y1,y2)] = Color.BLUE;
      }
        
      try  {                                        /*Sicherheits try-catch */
        BigL.setText(infelder,auffelder,new Point(Math.min(x1,x2),Math.min(y1, y2)));
        BigL.setText(zaehlfelderoben, zaehlfarbeoben, new Point(Math.min(x1,x2), -1));
        BigL.setText(zaehlfelderlinks, zaehlfarbelinks, new Point(-1,Math.min(y1, y2)));
        BigL.showLabel(false);
        BigL.setVisible(true);
      }
                          /* Hier werden Fehler bei BigL.settext abgefangen */
      catch (Exception fehler)  { 
        JOptionPane.showMessageDialog(this,
            "Die Aktualisierung der Ansicht hat nicht funktioniert. Wahrscheinlich befindet sich irgendwo in den Daten ein Fehler." + lineSeparator + 
            "Es könnte helfen, die eben bearbeiteten Felder auf zwischendurch erst einmal auf andere Werte zu stellen (z.B. durch Rückgängig)." + lineSeparator + 
            "Fehler:" + lineSeparator +
            fehler.toString(), 
            "Fehler",
            JOptionPane.ERROR_MESSAGE);
        menuRuck.setEnabled(true);
        return;
      }
      menuRuck.setEnabled(true);
    }
                    /* Hier werden Fehler von weiter oben,
                     *  also beim Verstehen der Benutzereingaben abgefangen */
    catch (Exception fehler)  {
      JOptionPane.showMessageDialog(this,
          "Die Übernahme dieser Daten ist aufgrund folgenden Fehlers gescheitert:" + lineSeparator +
          fehler.toString(),
          "Fehler",
          JOptionPane.ERROR_MESSAGE);
      return;
    }
  }
    
 
  /**
   *  ---Private Methoden---------------
   */
  /*========================================================================*/
  private JMenu createMenuDatei()  {
  /*========================================================================*/
    JMenu menuDatei = new JMenu("Datei");

                                                     /* Neu                 */
    JMenuItem menuNeu;
    menuNeu = new JMenuItem("Neu       (Minies Auswahl rücksetzen)");
    setCtrlAccelerator(menuNeu, 'N');
    menuNeu.addActionListener(this);
    menuDatei.add(menuNeu);
                                                     /* Öffnen              */
    JMenuItem menuOffnen;
    menuOffnen = new JMenuItem("Öffnen");
    setCtrlAccelerator(menuOffnen, 'O');
    menuOffnen.addActionListener(this);
    menuDatei.add(menuOffnen);
                                                     /* Speichern           */
    JMenuItem menuSpeichern;
    menuSpeichern = new JMenuItem("Speichern");
    setCtrlAccelerator(menuSpeichern, 'S');
    menuSpeichern.addActionListener(this);
    menuDatei.add(menuSpeichern);
                                                     /* Separator           */
    menuDatei.addSeparator();
                                                     /* Text-Bild Drucken   */
    JMenuItem menuDrucken;
    menuDrucken = new JMenuItem("Text-Bild Drucken");
    setCtrlAccelerator(menuDrucken, 'D');
    menuDrucken.addActionListener(this);
    menuDatei.add(menuDrucken);
                                                     /* Separator           */
    menuDatei.addSeparator();
                                             /* Text erstellen  & Clipboard */
    JMenuItem menuFertig;
    menuFertig = new JMenuItem("Text erstellen & Clipboard");
    setCtrlAccelerator(menuFertig, 'T');
    menuFertig.addActionListener(this);
    menuDatei.add(menuFertig);
                                                     /* Separator           */
    menuDatei.addSeparator();
                                               /* Text erstellen  & Drucken */
    JMenuItem menuPrint;
    menuPrint = new JMenuItem("Text erstellen & Drucken");
    setCtrlAccelerator(menuPrint, 'P');
    menuPrint.addActionListener(this);
    menuDatei.add(menuPrint);
                                                     /* Separator           */
    menuDatei.addSeparator();
                                                     /* Kalender-Export     */
    JMenuItem menuKalenderExport;
    menuKalenderExport = new JMenuItem("Termine als ZIP exportieren");
    setCtrlAccelerator(menuKalenderExport, 'K');
    menuKalenderExport.addActionListener(this);
    menuDatei.add(menuKalenderExport);
                                                     /* Separator           */
    menuDatei.addSeparator();
                                                     /* Schließen           */
    JMenuItem menuSchliessen;
    menuSchliessen = new JMenuItem("Miniplaner beenden");
    setCtrlAccelerator(menuSchliessen, 'B');
    menuSchliessen.addActionListener(this);
    menuDatei.add(menuSchliessen);
    return menuDatei;
  }
  /*========================================================================*/ 
  private JMenu createMenuBearbeiten()  {
  /*========================================================================*/
    JMenu menuBearbeiten = new JMenu("Bearbeiten");

                                                     /* Messen              */
    JMenuItem menuMessen;
    menuMessen = new JMenuItem("Messenkalender");
    setCtrlAccelerator(menuMessen, 'E');
    menuMessen.addActionListener(this);
    menuBearbeiten.add(menuMessen);
                                                     /* Separator           */
    menuBearbeiten.addSeparator();
                                                     /* Ministranten        */
    menuMinistranten = new JMenu("Ministranten");
    JMenuItem menuMinistrantenneu = new JMenuItem("Neu");
    setCtrlAccelerator(menuMinistrantenneu, 'I');
    menuMinistrantenneu.addActionListener(this);
    menuMinistranten.add(menuMinistrantenneu);
    JMenuItem menuMinistrantenchange = new JMenuItem("Ändern");
    setCtrlAccelerator(menuMinistrantenchange, 'C');
    menuMinistrantenchange.addActionListener(this);
    menuMinistranten.add(menuMinistrantenchange);
    JMenuItem menuMinistrantenerase = new JMenuItem("Löschen");
    setCtrlAccelerator(menuMinistrantenerase, 'L');
    menuMinistrantenerase.addActionListener(this);
    menuMinistranten.add(menuMinistrantenerase);
    menuBearbeiten.add(menuMinistranten);
                                                     /* Separator           */
    menuBearbeiten.addSeparator();
                                                     /* Standard-Messen     */
    JMenu menuStandardMessen = new JMenu("Standard-Messen");
    JMenuItem menuStandardMessenneu = new JMenuItem(" Neu");
    setCtrlAccelerator(menuStandardMessenneu, 'Z');
    menuStandardMessenneu.addActionListener(this);
    menuStandardMessen.add(menuStandardMessenneu);
    JMenuItem menuStandardMessenerase = new JMenuItem(" Löschen");
    setCtrlAccelerator(menuStandardMessenerase, 'W');
    menuStandardMessenerase.addActionListener(this);
    menuStandardMessen.add(menuStandardMessenerase);
    menuBearbeiten.add(menuStandardMessen);
                                                     /* Separator           */
    menuBearbeiten.addSeparator();
                                                     /* Ansicht             */
    JMenuItem menuAnsicht;
    menuAnsicht = new JMenuItem("Ansicht");
    setCtrlAccelerator(menuAnsicht, 'A');
    menuAnsicht.addActionListener(this);
    menuBearbeiten.add(menuAnsicht);
                                                     /* Separator           */
    menuBearbeiten.addSeparator();
                                                     /* Rückgängig          */
    menuRuck = new JMenuItem("Rückgängig");
    setCtrlAccelerator(menuRuck, 'R');
    menuRuck.setEnabled(false);
    menuRuck.addActionListener(this);
    menuBearbeiten.add(menuRuck);
    return menuBearbeiten;
  }
  
  /*========================================================================*/
  private JMenu createMenuExtras()  {
  /*========================================================================*/
    JMenu menuExtras = new JMenu("Extras");

                                                     /* Autosave            */
    menuAutosave = new JCheckBoxMenuItem("Autosave");
    setCtrlAccelerator(menuAutosave, 'U');
    menuAutosave.addActionListener(this);
    menuExtras.add(menuAutosave);
                                                     /* Separator           */
    menuExtras.addSeparator();
                                                     /* Farbe normal        */
    menuFarbe = new JMenuItem("Farbe normal");
    setCtrlAccelerator(menuFarbe, 'F');
    menuFarbe.addActionListener(this);
    menuExtras.add(menuFarbe);
                                                     /* Separator           */
    menuExtras.addSeparator();
                                              /* Minis nach Alter auflisten */
    menuAlter = new JCheckBoxMenuItem("Minis nach Alter auflisten");
    setCtrlAccelerator(menuAlter, 'M');
    menuAlter.addActionListener(this);
    menuExtras.add(menuAlter);
                                                     /* Separator           */
    menuExtras.addSeparator();
                                                     /* Farbe normal        */
    JMenuItem menuEinstellung = new JMenuItem("Einstellungen speichern");
    setCtrlAccelerator(menuEinstellung, 'G');
    menuEinstellung.addActionListener(this);
    menuExtras.add(menuEinstellung);
    
    return menuExtras;
  }
  
  /*========================================================================*/ 
  private JMenu createMenuHilfe()  {
  /*========================================================================*/
    JMenu jmenuHilfe = new JMenu("Hilfe");

                                                     /* Hilfe               */
    JMenuItem menuHilfe;
    menuHilfe = new JMenuItem("Hilfe");
    setCtrlAccelerator(menuHilfe, 'H');
    menuHilfe.setEnabled(true);
    menuHilfe.addActionListener(this);
    jmenuHilfe.add(menuHilfe);
    return jmenuHilfe;
  }
  
  /**
   * Diese Methode setzt den Accelerator als "Buchstabe + STRG-Taste"
   */
  /*========================================================================*/
  private void setCtrlAccelerator(JMenuItem mi, char acc) {
  /*========================================================================*/
    KeyStroke ks = KeyStroke.getKeyStroke(acc, InputEvent.CTRL_DOWN_MASK);
    mi.setAccelerator(ks);
  }
  

  /**
   * Einstellungen zur Ansicht von MyLabel aus Datei
   * Achtung: static: wird auch in Form1 benutzt
   */
  /*========================================================================*/
  public void AnsichtLaden(MessenMiniesLabel mylabel, boolean abspeins)  {
  /*========================================================================*/
    String datenkette = "";                          /*zum Auslesen         */
                           /* Zwischenspeicherung für herausgelesene Werte: */
    String schriftart = null;
    String klamm = null;
                   /* in der Datei ist die Schriftgröße in Float dargestellt*/
    int schriftgroesse = 0;
    int indx = 0;
    boolean pruf = true;
    Point feldgroesse = new Point();
    Point feldabstand = new Point();
    int name = 0, messe = 0;
                                                     /*Aus Datei lesen      */
    try  {
      datenkette = Utf8TextFiles.read(mypathstring + save2);
    }
    catch (IOException fehler)   {
       JOptionPane.showMessageDialog(this,
          "Fehler beim Laden der Datei " + mypathstring + save2 + lineSeparator +
          "Unter Umständen ist das einzige Problem, dass Sie die Ansicht neu einstellen müssen, vielleicht stürzt das Programm auch gleich ab." + lineSeparator +
          "Viel Spaß!" + lineSeparator +
          fehler.toString(),
          "Vielleicht egal",
          JOptionPane.INFORMATION_MESSAGE);
       return;
    }
    try  {
                                      /* ersten oder zweiten Teil auslesen? */
      if (abspeins == false)
        datenkette = datenkette.substring(datenkette.indexOf(MinieSize.mianse));
                                               /* Daten aus String auslesen */
                                                     /* Startposition       */
      indx = datenkette.indexOf(MinieSize.miansa);
      if (indx < 0)                              /* <Ansicht Eigenschaften> */
        pruf = false;                                /* Fehler aufgetreten  */
      if (pruf == true) {
        datenkette = datenkette.substring(indx + MinieSize.miansa.length());
        indx = datenkette.indexOf(MinieSize.miansSchriftart);
        if (indx < 0)                           /* <Eigenschaft Schriftart= */
          pruf = false;                              /* Fehler aufgetreten  */
        else {
          datenkette = datenkette.substring(indx + MinieSize.miansSchriftart.length());
          klamm = datenkette.substring(0, datenkette.indexOf(MinieSize.mitokenee));
          String value = getMinistrantValue(klamm);
          if (value != null)
            schriftart = value;
          else
            pruf = false;                            /* Fehler aufgetreten  */
        }
      }
      if (pruf == true) {
        indx = datenkette.indexOf(MinieSize.miansSchriftgroesse);
        if (indx < 0)                       /* <Eigenschaft Schriftgroesse= */
          pruf = false;                              /* Fehler aufgetreten  */
        if (pruf == true) {
          datenkette = datenkette.substring(indx + MinieSize.miansSchriftgroesse.length());
          klamm = datenkette.substring(0, datenkette.indexOf(MinieSize.mitokenee));
          String value = getMinistrantValue(klamm);
          if (value != null)
            schriftgroesse = Integer.valueOf(value).intValue();
          else
            pruf = false;                            /* Fehler aufgetreten  */
        } 
      }
      if (pruf == true) {
        indx = datenkette.indexOf(MinieSize.miansFeldbreite);
        if (indx < 0)                           /* <Eigenschaft Feldbreite= */
          pruf = false;                              /* Fehler aufgetreten  */
        if (pruf == true) {
          datenkette = datenkette.substring(indx + MinieSize.miansFeldbreite.length());
          klamm = datenkette.substring(0, datenkette.indexOf(MinieSize.mitokenee));
          String value = getMinistrantValue(klamm);
          if (value != null)
            feldgroesse.x = Integer.valueOf(value).intValue();
          else
            pruf = false;                            /* Fehler aufgetreten  */
        } 
      }
      if (pruf == true) {
        indx = datenkette.indexOf(MinieSize.miansFeldHoehe);
        if (indx < 0)                            /* <Eigenschaft FeldHoehe= */
          pruf = false;                              /* Fehler aufgetreten  */
        if (pruf == true) {
          datenkette = datenkette.substring(indx + MinieSize.miansFeldHoehe.length());
          klamm = datenkette.substring(0, datenkette.indexOf(MinieSize.mitokenee));
          String value = getMinistrantValue(klamm);
          if (value != null)
            feldgroesse.y = Integer.valueOf(value).intValue();
          else
            pruf = false;                            /* Fehler aufgetreten  */
        } 
      }
      if (pruf == true) {
        indx = datenkette.indexOf(MinieSize.miansAbstandx);
        if (indx < 0)                            /* <Eigenschaft x-Abstand= */
          pruf = false;                              /* Fehler aufgetreten  */
        if (pruf == true) {
          datenkette = datenkette.substring(indx + MinieSize.miansAbstandx.length());
          klamm = datenkette.substring(0, datenkette.indexOf(MinieSize.mitokenee));
          String value = getMinistrantValue(klamm);
          if (value != null)
            feldabstand.x = Integer.valueOf(value).intValue();
          else
            pruf = false;                            /* Fehler aufgetreten  */
        } 
      }
      if (pruf == true) {
        indx = datenkette.indexOf(MinieSize.miansAbstandy);
        if (indx < 0)                            /* <Eigenschaft y-Abstand= */
          pruf = false;                              /* Fehler aufgetreten  */
        if (pruf == true) {
          datenkette = datenkette.substring(indx + MinieSize.miansAbstandy.length());
          klamm = datenkette.substring(0, datenkette.indexOf(MinieSize.mitokenee));
          String value = getMinistrantValue(klamm);
          if (value != null)
            feldabstand.y = Integer.valueOf(value).intValue();
          else
            pruf = false;                            /* Fehler aufgetreten  */
        } 
      }
      if (pruf == true) {
        indx = datenkette.indexOf(MinieSize.miansMessenfeldbreite);
        if (indx < 0)                     /* <Eigenschaft Messenfeldbreite= */
          pruf = false;                              /* Fehler aufgetreten  */
        if (pruf == true) {
          datenkette = datenkette.substring(indx + MinieSize.miansMessenfeldbreite.length());
          klamm = datenkette.substring(0, datenkette.indexOf(MinieSize.mitokenee));
          String value = getMinistrantValue(klamm);
          if (value != null)
            messe = Integer.valueOf(value).intValue();
          else
            pruf = false;                            /* Fehler aufgetreten  */
        } 
      }
      if (pruf == true) {
        indx = datenkette.indexOf(MinieSize.miansNamensfeldbreite);
        if (indx < 0)                           /* <Eigenschaft Schriftart= */
          pruf = false;                              /* Fehler aufgetreten  */
        if (pruf == true) {
          datenkette = datenkette.substring(indx + MinieSize.miansNamensfeldbreite.length());
          klamm = datenkette.substring(0, datenkette.indexOf(MinieSize.mitokenee));
          String value = getMinistrantValue(klamm);
          if (value != null)
            name = Integer.valueOf(value).intValue();
          else
            pruf = false;                            /* Fehler aufgetreten  */
        } 
      }
      if (pruf == true) {
        indx = datenkette.indexOf(MinieSize.mianse);
        if (indx < 0)                           /* <Eigenschaft Schriftart= */
          pruf = false;                              /* Fehler aufgetreten  */
      }
      if (pruf != true)
        JOptionPane.showMessageDialog(this,
            "Fehler bei den Einstellungen (Datei=\"" + mypathstring + save2 + "\") aufgetreten." ,
            "Fehler",
            JOptionPane.INFORMATION_MESSAGE);

      mylabel.setSizes(schriftart,
                       schriftgroesse,
                       feldgroesse.x,                /* x = Feldbreite      */
                       feldgroesse.y,                /* y = Feldhöhe        */
                       feldabstand.x,                /* x = Breite-Abstand  */
                       feldabstand.y,                /* y = Höhe-Abstand    */
                       name,                         /* Breite Namensfeld   */
                       messe);                       /* Breite Messenfeld   */
    }
    catch (Exception fehler)   {
       JOptionPane.showMessageDialog(this,
          "Irgendwas in " + mypathstring + save2 + " ist nicht ganz OK." + lineSeparator + 
          "Deshalb wird nun eine Standardansicht angezeigt." + lineSeparator + 
          "Folgendes Problem trat auf:" + lineSeparator + 
           fehler.toString() + lineSeparator + 
           "Das Programm müsste eigentlich (abgesehen von einer falschen Voreinstelung der Ansicht normal laufen.",
           "Vielleicht egal",
           JOptionPane.INFORMATION_MESSAGE);
      mylabel.setSizes("Small Fonts", 10, 15, 12, 3, 1, 45, 80);
      return;
    }

  }

    
   /**
   * Object "Minie" aus Ministrant-Eintrag der "Minies.txt" Datei erzeugen.
   */
  /*========================================================================*/
  private Minie createMinistrantMinie(String ministrant)  {
  /*========================================================================*/
    String klamm = null;
    boolean pruf = true;
    Minie minie = new Minie ();
    String misave = new String (ministrant);
    
    int indx = ministrant.indexOf(MinieSize.minamea);
    if (indx < 0)                                   /* <Ministrant Name=    */
      pruf = false;                                  /* Fehler aufgetreten  */
    if (pruf == true) {
      klamm = ministrant.substring(indx + MinieSize.minamea.length());
      String name = getMinistrantValue(klamm);
      if (name != null) {
        minie.Name = name;
        ministrant = ministrant.substring(ministrant.indexOf(MinieSize.mitokene) + 1);
      }
      else
        pruf = false;                                /* Fehler aufgetreten  */
    }
    if (pruf == true) {
      indx = ministrant.indexOf(MinieSize.midatum);
      if (indx < 0)                                  /* <Geburtsdatum Datum=*/
        pruf = false;                                /* Fehler aufgetreten  */
    }
     if (pruf == true) {
      klamm = ministrant.substring(indx + MinieSize.midatum.length());
      String datum = getMinistrantValue(klamm);
      if (datum != null) {
        minie.Geburtsdatum = new String (datum.substring(6,10) + 
                                         datum.substring(3,5) + 
                                         datum.substring(0,2));
        ministrant = ministrant.substring(ministrant.indexOf(MinieSize.mitokene) + 1);
      }
      else
        pruf = false;                                /* Fehler aufgetreten  */
    }
     
                   /* alle nicht-können Tage Standardwert zuweisen (0-Wert) */
    for (int y = 0; y < minie.kannNicht.length; y++)
      minie.kannNicht[y] = new MesseKalender(0);
    
    if (pruf == true) {
      indx = ministrant.indexOf(MinieSize.mikanna);
      if (indx >= 0) {                           /* <kann nicht ministrieren>*/
        ministrant = ministrant.substring(ministrant.indexOf(MinieSize.mitokene) + 1);
        
        for (int y = 0; y < minie.kannNicht.length; y++) {
          int indt = ministrant.indexOf(MinieSize.mikannt.substring(0,
                                       (MinieSize.mikanntdtag - 1)));
          int inds = ministrant.indexOf(MinieSize.mikannt.substring(MinieSize.mikanntdtag + 2, 
                                       (MinieSize.mikanntdstunde - 1)));
                                                /* <Tag="t" Stunde="ss.mm"> */
          if ((inds - indt) == ((MinieSize.mikanntdstunde - 1)- (MinieSize.mikanntdtag + 2))) {
            klamm = ministrant.substring(indt + MinieSize.mikannt.substring(0,
                                               (MinieSize.mikanntdtag - 1)).length()); 
            if (klamm == null) {
              pruf = false;                          /* Fehler aufgetreten  */
              break;
            }
                                                     /* Wochentag 0 bis 6   */
            String tag = getMinistrantValue(klamm);
            int twochentag = Integer.valueOf(tag).intValue();
            klamm = ministrant.substring(inds + MinieSize.mikannt.substring(MinieSize.mikanntdtag + 2,
                                               (MinieSize.mikanntdstunde - 1)).length()); 
            if (klamm == null) {
              pruf = false;                          /* Fehler aufgetreten  */
              break;
            }
                                                     /* Stunde:Minute       */
            String stunde = getMinistrantValue(klamm);
            int tstunde = Integer.valueOf(stunde.substring(0, 2)).intValue();
            int tminute = Integer.valueOf(stunde.substring(3, 5)).intValue();
            minie.kannNicht[y] = new MesseKalender(2000, 1, 2 + twochentag, tstunde, tminute);
          }
          ministrant = ministrant.substring(ministrant.indexOf(MinieSize.mitokene) + 1);
          indt = ministrant.indexOf(MinieSize.mikannt.substring(0,
                                       (MinieSize.mikanntdtag - 1)));
          indx = ministrant.indexOf(MinieSize.mikanne);
          if ((indt < 0)   &&
              (indx >= 0)) {
            ministrant = ministrant.substring(ministrant.indexOf(MinieSize.mitokene) + 1);
            break;
          }
        }
      }
    }
    if (pruf == true) {
      indx = ministrant.indexOf(MinieSize.miweicha);
      if (indx < 0)                                  /* <kann Weihrauch=    */
        pruf = false;                                /* Fehler aufgetreten  */
    }
    if (pruf == true) {
      klamm = ministrant.substring(indx + MinieSize.miweicha.length());
      String weich = getMinistrantValue(klamm);
      if (weich != null) {
        if (weich.equals("j"))
          minie.WeihFhk = true;                      /* Weihrauch fähig     */
        else
          minie.WeihFhk = false;                     /* Weihrauch unfähig   */
      }
    }
    if (pruf == true) {
      ministrant = ministrant.substring(ministrant.indexOf(MinieSize.mitokene) + 1);
      indx = ministrant.indexOf(MinieSize.minamee);
      if (indx < 0)                                  /* </Ministrant>       */
        pruf = false;                                /* Fehler aufgetreten  */
    }
    if (pruf != true) {
      JOptionPane.showMessageDialog(this,
          "Fehler beim Laden der Datei \"" + mypathstring + save + "\"" + lineSeparator + 
          "Der Eintrag :" + lineSeparator + 
          "\""  + lineSeparator + misave + lineSeparator + "\"" + lineSeparator +
          "fehlerhaft",
          "Fehler",
          JOptionPane.ERROR_MESSAGE);
      minie = null;                                  /* Fehler aufgetreten  */
    }
    return (minie);
  }
  
   /**
   * Ministrant-Eintrag für "Minies.txt" Datei erzeugen.
   */
  /*========================================================================*/
  public String createMinistrantXml(Minie minie)  {
  /*========================================================================*/
    String kette = new String ();
    byte [] hilfh1, hilfh2;
    kette = MinieSize.minamea;                       /* <Ministrant Name=   */
                                                     /* "Name"              */
    kette = kette + MinieSize.midelims + minie.Name + MinieSize.midelims; 
    kette = kette + MinieSize.mitokene + lineSeparator;  /* >\n             */
    
    kette = kette + "  " + MinieSize.midatum;        /* <Geburtsdatum Datum=*/
                                                     /* "TT.MM.JJJJ"        */
    kette = kette + MinieSize.midelims +
                    minie.Geburtsdatum.substring(6,8) + "." +
                    minie.Geburtsdatum.substring(4,6) + "." + 
                    minie.Geburtsdatum.substring(0,4) +
                    MinieSize.midelims; 
                                                     /*/>\n                 */
    kette = kette + MinieSize.mitokenee + lineSeparator;
                                                 /* kann nicht ministrieren */
    if (!minie.kannNicht[0].equals(new MesseKalender(0))) {
                                             /* <kann nicht ministrieren>\n */
      kette = kette + "  " + MinieSize.mikanna + lineSeparator;
                                                     /* alle MesseKalender  */
      for (int y = 0; y < minie.kannNicht.length; y++) {
        MesseKalender kalnicht = minie.kannNicht[y];
        if (kalnicht.equals(new MesseKalender(0)))
          break;                                     /* nicht vorhanden     */
                                                /* <Tag="t" Stunde="ss.mm"> */
        byte [] kannb = MinieSize.mikannt.getBytes(StandardCharsets.UTF_8);
        int tag = minie.kannNicht[y].getDayOfWeek();
        int hour = minie.kannNicht[y].getHour();
        int minute = minie.kannNicht[y].getMinute();
        hilfh1 = Integer.toString(tag).getBytes(StandardCharsets.UTF_8);
        kannb[MinieSize.mikanntdtag] = hilfh1[0];        /* Wochentag           */
        hilfh1 = Integer.toString(hour / 10).getBytes(StandardCharsets.UTF_8);
        hilfh2 = Integer.toString(hour % 10).getBytes(StandardCharsets.UTF_8);
        kannb[MinieSize.mikanntdstunde] = hilfh1[0];
        kannb[MinieSize.mikanntdstunde + 1] = hilfh2[0];
        hilfh1 = Integer.toString(minute / 10).getBytes(StandardCharsets.UTF_8);
        hilfh2 = Integer.toString(minute % 10).getBytes(StandardCharsets.UTF_8);
        kannb[MinieSize.mikanntdminute] = hilfh1[0];
        kannb[MinieSize.mikanntdminute + 1] = hilfh2[0];
        kette = kette + "    " + new String(kannb, StandardCharsets.UTF_8) + lineSeparator;
      }
                                              /* </kann nicht ministrieren>\n */
      kette = kette + "  " + MinieSize.mikanne + lineSeparator;
    }
    String weich = null;
    if (minie.WeihFhk == true)                       /* Weihrauch fähig     */
        weich = "j";
    else
        weich = "n";
                                                 /* <kann Weihrauch="x"/>\n */
    kette = kette + "  " + MinieSize.miweicha + MinieSize.midelims +
                           weich + 
                           MinieSize.midelims + MinieSize.mitokenee + lineSeparator;
                                                     /* </Ministrant>\n     */
    kette = kette + MinieSize.minamee + lineSeparator;  
    return (kette);
  }
  
  /**
   * Einstellung-Eintrag für "Einstellungen.txt" Datei erzeugen.
   * @param <code>mandatory</code> Bedingung für Return.
   * @return 
   *  - falls <code>mandatory</code> <code>true</code> wird der String immer erzeugt.
   *  - falls <code>mandatory</code> <code>false</code> wird der String erzeugt
   *    nur wenn mindenstens ein Parameter sich geändert hat.
   */
  /*========================================================================*/
  public String createEinstellungXml(boolean mandatory)  {
  /*========================================================================*/
    String kette = null;
    Rectangle bounds = getExtendedState() == NORMAL || normalBounds == null
        ? getBounds() : normalBounds;
    if (getExtendedState() == NORMAL)
      normalBounds = new Rectangle(bounds);
    
    int aktLocationFramex = bounds.x;           /* aktuelle Position Frame x*/
    int aktLocationFramey = bounds.y;           /* aktuelle Position Frame y*/
    int aktSizeFramex = bounds.width;           /* aktuelle Größe Frame x   */
    int aktSizeFramey = bounds.height;          /* aktuelle Größe Frame y   */
    int aktStatusFrame = getExtendedState();
    int autosave = 0;
    String alter = "N";
                                                     /* Autosave            */
    if (timer.getEnabled() == true)
      autosave = timer.getInterval();
    else
      autosave = 1;
                                                     /* Alter               */
    if (getAlterOn())
      alter = "Y";
    else
      alter = "N";
    
    int aktTimeriFrame = autosave;                /* aktuelle Autosave Zeit */
    String aktAlterFrame = alter;        /* akt. Minis nach Alter auflisten */
    
    boolean parchange = true;                     /* Einstellungen geändert */
    
    if ((locationFramex == aktLocationFramex)  &&
        (locationFramey == aktLocationFramey)  &&
        (sizeFramex == aktSizeFramex)          &&
        (sizeFramey == aktSizeFramey)          &&
        (statusFrame == aktStatusFrame)        &&
        (timeriFrame == aktTimeriFrame)        &&
        (alterFrame.equals(aktAlterFrame)))
      parchange = false;                    /* Einstellungen nicht geändert */
    
    if ((mandatory == false)   &&
    	(parchange == false)) {
      return (null);
    }
                                                     /* <Main Window>       */
    kette = new String(MinieSize.miwina);
    kette =  kette + lineSeparator;                  /* >\n                 */
                                                     /* <Window Position    */ 
    kette = kette + "  " + MinieSize.miwinpos; 
                                                     /* X=  Y=              */
    kette = kette + MinieSize.miwinposx +
            MinieSize.midelims +
            Integer.toString(aktLocationFramex) + 
            MinieSize.midelims +
            new String(" ") +
            MinieSize.miwinposy +
            MinieSize.midelims +
            Integer.toString(aktLocationFramey) +
            MinieSize.midelims;
                                                     /* />\n                */
    kette = kette + MinieSize.mitokenee + lineSeparator;
                                                     /* <Window Size        */ 
    kette = kette + "  " + MinieSize.miwinsize; 
                                                     /* Width=  Height=     */
    kette = kette + MinieSize.miwinsizew +
            MinieSize.midelims +
            Integer.toString(aktSizeFramex) + 
            MinieSize.midelims +
            new String(" ") +
            MinieSize.miwinsizeh +
            MinieSize.midelims +
            Integer.toString(aktSizeFramey) +
            MinieSize.midelims;
                                                     /* />\n                */
    kette = kette + MinieSize.mitokenee + lineSeparator;
                                                     /* <Window State=      */ 
    kette = kette + "  " + MinieSize.miwinstate;
    kette = kette + MinieSize.midelims +
            Integer.toString(aktStatusFrame) + 
            MinieSize.midelims;
                                                     /* />\n                */
    kette = kette + MinieSize.mitokenee + lineSeparator;
                                                  /* <Window Autosave Time= */ 
    kette = kette + "  " + MinieSize.miwinsave;
    kette = kette + MinieSize.midelims +
            Integer.toString(autosave) + 
            MinieSize.midelims;
                                                     /* />\n                */
    kette = kette + MinieSize.mitokenee + lineSeparator;
                                                     /* <Window Sort Age=   */ 
    kette = kette + "  " + MinieSize.miwinage;
    kette = kette + MinieSize.midelims +
            alter + 
            MinieSize.midelims;
                                                     /* />\n                */
    kette = kette + MinieSize.mitokenee + lineSeparator;
                                                     /* </Main Window>      */
    kette = kette + MinieSize.miwine + lineSeparator;
                                           /* Frame Parameter aktualisieren */
    locationFramex = aktLocationFramex;
    locationFramey = aktLocationFramey;
    sizeFramex = aktSizeFramex;
    sizeFramey = aktSizeFramey;
    statusFrame = aktStatusFrame;
    timeriFrame = aktTimeriFrame;
    alterFrame = aktAlterFrame;
    
    return (kette);
  }
     
   /**
   * @return : aus "value" die <code>value</code> als Strig liefern,
   *           sonst <code>null</code>.
   */
  /*========================================================================*/
  private String getMinistrantValue(String klamm)  {
  /*========================================================================*/
    int inda, inde;
    String ret = null;
    inda = klamm.indexOf(MinieSize.midelims);         /* "                   */
    if (inda != 0)                                    /* Eintrag fehlerhaft  */
      return (ret);
    klamm = klamm.substring(MinieSize.midelims.length());
    inde = klamm.indexOf(MinieSize.midelims);        /* "                   */
    if (inde < 0 )                                   /* Eintrag fehlerhaft  */
      return (ret);
    ret = klamm.substring(0, inde);                  /* value               */
    return (ret);
  }
  
   /**
   * @return : <code>MessenMiniesLabel</code> um  aktuelle Ansicht-Parameter
   *           zu erfahren.
   */
  /*========================================================================*/
  public MessenMiniesLabel getLabelParameter()  {
  /*========================================================================*/
     return (BigL);
  } 
  
   /**
   * @return : <code>true</code> als boolean falls Auflistung
   *           der Ministranten  nach Alter eingeschaltet ist,
   *           sonst  <code>false</code>,
   */
  /*========================================================================*/
  public boolean getAlterOn()  {
  /*========================================================================*/
    boolean ret;
    if (alter)
        ret = true;
    else
        ret = false;
    return (ret);
  } 
  
   /**
   * Liste der Ministranten nach aufsteigendem Alter ordnen
   */
  /*========================================================================*/
  public boolean sortAlter(Minie[] minies, int zahl)  {
  /*========================================================================*/
    boolean ret = true;
    Minie kurz = new Minie();
    int i, y, z, x;
    try {
      for (x = 0; x < zahl; x++)
        for (i = 0; i < zahl; i++) {
          z = zahl - i - 1;
          for (y = i; y < z; y++) {
            int mini1 = Integer.valueOf(minies[y].Geburtsdatum).intValue();
            int mini2 = Integer.valueOf(minies[(y + 1)].Geburtsdatum).intValue();
            if (mini2 < mini1)    {                  /* mini2 älter als mini1 */
              kurz = minies[y];
              minies[y] = minies[(y + 1)];
              minies[(y + 1)] = kurz;
           }
        }
      }
    }
    catch (Exception fehler){
      JOptionPane.showMessageDialog(this,
          "Beim Ordnen der Ministranten nach Alter ist der Fehler aufgetreten :" + lineSeparator +
          fehler.toString(),
          "Fehler",
          JOptionPane.ERROR_MESSAGE);
      ret = false;
    }

    return (ret);
  } 
   
   /**
   * Liste der Ministranten nach aufsteigendem Name ordnen
   */
  /*========================================================================*/
  public boolean sortAlphabet(Minie[] minies, int zahl)  {
  /*========================================================================*/
    boolean ret = true;
    Minie kurz = new Minie();
    int i, y, z, x;
    try {
      for (x = 0; x < zahl; x++)
        for (i = 0; i < zahl; i++) {
          z = zahl - i - 1;
          for (y = i; y < z; y++) {
            if (minies[y].Name.toUpperCase().compareTo(minies[(y + 1)].Name.toUpperCase()) > 0){ 
              kurz = minies[y];
              minies[y] = minies[(y + 1)];
              minies[(y + 1)] = kurz;
           }
        }
      }
    }
    catch (Exception fehler){
      JOptionPane.showMessageDialog(this,
          "Beim Ordnen der Ministranten nach Alphabet ist der Fehler aufgetreten :" + lineSeparator +
          fehler.toString(),
          "Fehler",
          JOptionPane.ERROR_MESSAGE);
      ret = false;
    }

    return (ret);
  } 
    /**
   * Liste der Ministranten für Druckausgabe sortieren
   */
  /*========================================================================*/
  public String sortPrintName(ArrayList minilist)  {
  /*========================================================================*/
	String ret = new String("");
	Collections.sort(minilist);
    Iterator itlist = minilist.iterator();
    String prename = new String("");
    while (itlist.hasNext()) {
      String aktname = (String) itlist.next();
      if (prename.equals("")) {                      /* 1. Eintrag          */
       	ret = ret + aktname;
       	prename = aktname;
      }
      else {                                         /* weitere Einträge    */
        int indxpre = prename.indexOf(" ");
        int indxakt = aktname.indexOf(" ");
        if ((indxpre > 0)  &&                        /* Vorname vorhanden   */
        	(indxakt > 0)) {
          String fprename = prename.substring(0, indxpre);
          String faktname = aktname.substring(0, indxakt);
          if (fprename.equals(faktname))             /* Familienname gleich */
        	ret = ret + " & " + aktname.substring(indxakt + 1);
          else
        	ret = ret + ", " + aktname;
            prename = aktname;
          }
        else {                                    /* kein Vorname vorhanden */
          ret = ret + ", " + aktname;
          prename = aktname;	
        }
      }
    }  
    return (ret);
  }
  
  /**
   * Zeichnet ganz BigL (table) neu nach aktuellem felder
   */
  /*========================================================================*/ 
  private void initLabelsMiniplaner()  { 
  /*========================================================================*/
    BigL.setBackground(SystemColor.text);
                                           /* Übergabestrings leer erzeugen */
    String s_alle[] = new String[alle.length];
    String s_messen[] = new String[felder.length];
    String s_Soll[] = new String[felder.length];
    String s_felder[][] = new String[felder.length][alle.length];
    String s_zaehllinks[] = new String[alle.length];
    String s_zaehloben[] = new String[felder.length];
    
    for (int x = 0; x < s_alle.length; x++)
      s_alle[x] = new String("");
    for (int x = 0; x < s_messen.length; x++)
      s_messen[x] = new String("");
    for (int x = 0; x < s_messen.length; x++)
      s_Soll[x] = new String("");
    for (int x = 0; x < s_felder.length; x++)
      for (int y = 0; y < s_felder[x].length; y++)
        s_felder[x][y] = new String("");
    for (int x = 0; x < s_zaehllinks.length;x++)
      s_zaehllinks[x] = "";
    for (int x = 0; x < s_zaehloben.length;x++)
      s_zaehloben[x] = "";
    
                         /* Strichfarben mit Standard(Strich wie Hintergrund,
                          * Feld weiß)farbe füllen                          */
    Color vlinecolor[] = new Color[felder.length];
    Color hlinecolor[] = new Color[menge];
    Color backcolorzaehllinks[] = new Color[alle.length];
    Color backcolorzaehloben[] = new Color[felder.length];
    Color backcolorfelder[][] = new Color[felder.length][alle.length];
    for (int x = 0; x < vlinecolor.length; x++)
      vlinecolor[x] = BigL.getBackground();
    for (int x = 0; x < hlinecolor.length; x++)
      hlinecolor[x] = BigL.getBackground();
    for (int x = 0; x < backcolorzaehllinks.length; x++)
      backcolorzaehllinks[x] = Color.WHITE;
    for (int x = 0; x < backcolorzaehloben.length; x++)
      backcolorzaehloben[x] = Color.WHITE;
    for (int x = 0; x < backcolorfelder.length; x++)
      for (int y = 0; y < backcolorfelder[x].length; y++)
        backcolorfelder[x][y] = Color.WHITE;
 
    try  {                                         /* Sicherheits try-catch */
                                          /* Die Strings mit Werten füllen: */
                                                     /* Namen               */
      for (int x = 0; x < alle.length; x++)
        s_alle[x] = alle[x].Name;
    
                             /*Aufbereitung des Textes für die Messenlabels */
      String wt = "";
      String mins = "";
      for (int x = 0; x < felder.length; x++)  {
        if (felder[x].Messe.equals(new MesseKalender(0)))
          break;
        switch (felder[x].Messe.getDayOfWeek())  {
          case Calendar.SUNDAY - 1:
            wt = "So";
            break;
          case Calendar.MONDAY - 1:
            wt = "Mo";
            break;
          case Calendar.TUESDAY - 1:
            wt = "Di";
            break;
          case Calendar.WEDNESDAY - 1:
            wt = "Mi";
            break;
          case Calendar.THURSDAY - 1:
            wt = "Do";
            break;
          case Calendar.FRIDAY - 1:
            wt = "Fr";
            break;
          case Calendar.SATURDAY - 1:
            wt = "Sa";
            break;
          }
        if (felder[x].Messe.getMinute() < 10)
          mins = "0" + felder[x].Messe.getMinute();
        else
          mins = "" + felder[x].Messe.getMinute();
        s_messen[x] = "" + felder[x].Messe.getDay()+ lineSeparator + wt + lineSeparator + felder[x].Messe.getHour() + ":" + lineSeparator + mins;
      }
    
                                   /* Text, wie viele Minis benötigt werden */
      for (int x = 0; x < felder.length; x++)  {
        if (felder[x].Messe.equals(new MesseKalender(0)))
          break;
        s_Soll[x] = "" + felder[x].Soll.x + lineSeparator + "W" + felder[x].Soll.y;
      }
                           /* Erstellen des Textes und der Farben der Felder,
                            *  in die man die Kreuzchen setzt               */
      for (int x = 0; x < s_felder.length; x++)
        for (int y = 0; y < s_felder[x].length; y++)   {
                               /* Ministrant(x)  kann Messe(y) ministrieren */
          if (felder[x].kannMinie[y])
            backcolorfelder[x][y] = Color.WHITE;
          else           /* Ministrant(x)  kann Messe(y) nicht ministrieren */
            backcolorfelder[x][y] = Color.GRAY;
          if (felder[x].Inf[y] == FeldInformationen.MINISTRIEREN_NORMAL)
            s_felder[x][y] = "X";
          else if (felder[x].Inf[y] == FeldInformationen.MINISTRIEREN_WEIHRAUCH)
            s_felder[x][y] = "W";
          else
            s_felder[x][y] = "";
        }
                      /*Erstellen der Texte & Farben für die Mitzaehllabels */
      for (int y = 0; y < alle.length; y++)  {
        int a = 0, b = 0;
        for (int x = 0; x < felder.length;x++) {
          if (felder[x].Inf[y] == FeldInformationen.MINISTRIEREN_NORMAL)
            a++;
          else if( felder[x].Inf[y] == FeldInformationen.MINISTRIEREN_WEIHRAUCH)
            b++;
        }
        s_zaehllinks[y] = a + " W" + b;
                //Achtung: Farbreihenfolge muss bei MouseUp identisch sein
        if ((menuFarbe.getText().equals("Farbe normal") && a+b == 0) ||
            (menuFarbe.getText().equals("nur Weihrauch") && b == 0) ||
            (menuFarbe.getText().equals("ohne Weihrauch") && a == 0))
          backcolorzaehllinks[y] = Color.WHITE;
        else if ((menuFarbe.getText().equals("Farbe normal") && a+b == 1) || (menuFarbe.getText().equals("nur Weihrauch") && b == 1) || (menuFarbe.getText().equals("ohne Weihrauch") && a == 1))
          backcolorzaehllinks[y] = Color.LIGHT_GRAY;
        else if ((menuFarbe.getText().equals("Farbe normal") && a+b == 2) || (menuFarbe.getText().equals("nur Weihrauch") && b == 2) || (menuFarbe.getText().equals("ohne Weihrauch") && a == 2))
          backcolorzaehllinks[y] = Color.GREEN;
        else if ((menuFarbe.getText().equals("Farbe normal") && a+b == 3) || (menuFarbe.getText().equals("nur Weihrauch") && b == 3) || (menuFarbe.getText().equals("ohne Weihrauch") && a == 3))
          backcolorzaehllinks[y] = Color.YELLOW;
        else if ((menuFarbe.getText().equals("Farbe normal") && a+b == 4) || (menuFarbe.getText().equals("nur Weihrauch") && b == 4) || (menuFarbe.getText().equals("ohne Weihrauch") && a == 4))
          backcolorzaehllinks[y] = Color.ORANGE;
        else if ((menuFarbe.getText().equals("Farbe normal") && a+b == 5) || (menuFarbe.getText().equals("nur Weihrauch") && b == 5) || (menuFarbe.getText().equals("ohne Weihrauch") && a == 5))
          backcolorzaehllinks[y] = Color.RED;
        else if ((menuFarbe.getText().equals("Farbe normal") && a+b == 6) || (menuFarbe.getText().equals("nur Weihrauch") && b == 6) || (menuFarbe.getText().equals("ohne Weihrauch") && a == 6))
          backcolorzaehllinks[y] = Color.MAGENTA;
        else
          backcolorzaehllinks[y] = Color.BLUE;
      }
      for (int x = 0; x < felder.length; x++) {
        int a = 0, b = 0;
        for (int y = 0; y < alle.length;y++)  {
          if (felder[x].Inf[y] == FeldInformationen.MINISTRIEREN_NORMAL)
            a++;
          else if( felder[x].Inf[y] == FeldInformationen.MINISTRIEREN_WEIHRAUCH)
            b++;
        }
        s_zaehloben[x] = a + lineSeparator + "W" + b;
        try  {                /* nötig, da felder[x].Soll == null sein kann */
          if ((menuFarbe.getText().equals("Farbe normal") && a == felder[x].Soll.x && b == felder[x].Soll.y) ||
              (menuFarbe.getText().equals("nur Weihrauch") && b == felder[x].Soll.y) ||
              (menuFarbe.getText().equals("ohne Weihrauch") && a == felder[x].Soll.x ))
            backcolorzaehloben[x] = Color.GREEN;
          else if (menuFarbe.getText().equals("Farbe normal") &&
                   a + b > felder[x].Soll.x + felder[x].Soll.y)
            backcolorzaehloben[x] = new Color(0, 100, 0);
          else if (menuFarbe.getText().equals("Farbe normal") &&
                   a + b >= 2 &&
                   a + b == felder[x].Soll.x + felder[x].Soll.y - 1)
            backcolorzaehloben[x] = Color.ORANGE;
          else
            backcolorzaehloben[x] = Color.RED;
        }
        catch (Exception fehler){}
      }
    }
    catch (Exception fehler)   {
      JOptionPane.showMessageDialog(this,
          "Folgender Fehler ist aufgetreten bei dem Versuch die Texte zu erstellen, welche in den Feldern stehen, die gerade erzeugt/aktualisiert werden hätten sollen::" + lineSeparator +
          fehler.toString(),
          "Fehler",
          JOptionPane.ERROR_MESSAGE);
    }
                                                     /* An BigL übergeben   */
    try   {
      BigL.setTextAll(s_alle,              /* 0 row 0,1  ; String TextLeft[]        */
                      s_zaehllinks,        /* 1 row 0,1  ; String TextLeftZaehl[]   */
                      backcolorzaehllinks, /*            ; Color BackcolorLeftZaehl[]*/
                      s_messen,            /* Header 2,3 Datum,Tag,Uhrzeit der Messe ; String TextUp[]*/
                      s_Soll,              /* Header 2,3 Anzahl vorgegebene Ministranten, mit Weihrauch ; String TextUp2[]*/
                      s_zaehloben,         /* Header 2,3  akt. Auswahl Ministranten, mit Weihrauch ; String TextUpZaehl[]*/
                      backcolorzaehloben,  /*            ; Color BackcolorUpZaehl[]   */
                      s_felder,            /* Feld Vorbelegung ; String TextFelder[][]*/
                      backcolorfelder);    /* ; Color Background[][]*/
     }
    catch (Exception fehler) {
      JOptionPane.showMessageDialog(this,
          "Und zwar folgender:" + lineSeparator +
          fehler.toString() + lineSeparator +
          "Nur weil diese Meldung vom Programmierer und nicht von Java selbst erzeugt wurde, heißt das trotzdem, dass das Programm hiermit rettungslos tot ist." + lineSeparator + 
          "Nur aus Netigkeit steigt dieses Programm nicht an dieser Stelle aus." + lineSeparator + 
          "Es wird keinerlei Garantie übernommen, dass das was jetzt angezeigt wird auch korrekt ist (wahrscheinlich fehlt einfach alles oder ein Großteil)." + lineSeparator + 
          "Wenn das Programm wieder zum Laufen gebracht werden soll, dann weiß keiner wie das geht, aber versuchen kann man es damit, die letzte Einstellung (welche hierzu führte) rückgängig zu machen." + lineSeparator + 
          "Bei keinem allzu großen Datenverlust empfiehlt sich das Beenden des Programms.",
          " Extremer Fehler",
          JOptionPane.ERROR_MESSAGE);
      return;
    }
                                           /* Minies durch Linien abtrennen */
    try  {      /* denn falls ein Fehler auftritt überleben wir (glaube ich)*/

      for (int x = 0; x < menge; x++)
        if (x%3 == 0)
          hlinecolor[x] = Color.BLACK;
                                         /* Tage durch Linien verdeutlichen */
      for (int x = 0; x < felder.length; x++)  {
        if (felder[x].Messe.equals(new MesseKalender(0)))
          break;
        if (felder[x].Messe.getDayOfWeek() == 0 && (x == 0 || felder[x -1].Messe.getDayOfWeek() != 0))
          vlinecolor[x] = Color.RED;
        if (felder[x].Messe.getDayOfWeek() == 0 && x < s_messen.length - 1 && felder[x + 1].Messe.getDayOfWeek() != 0)
          vlinecolor[x + 1] = Color.GREEN;
        if (felder[x].Marker)
          vlinecolor[x] = Color.PINK;
      }
      BigL.setVerticalLines(vlinecolor);
      BigL.setHorizontalLines(hlinecolor);
      BigL.showLabel(false);                         /* table anzeigen      */
    }
    catch (Exception fehler)   {
       JOptionPane.showMessageDialog(this,
           "Tja, beim malen der Linien ist ein Fehler aufgetreten. Ob's schlimm ist wird die Zukunft zeigen.",
           "Fehler",
           JOptionPane.INFORMATION_MESSAGE);
    }
  }
   
  /**
   * Neu wegen Swing
   * 
   */
  /*========================================================================*/   
  public void actionPerformed(ActionEvent event) {
  /*========================================================================*/
    String cmd = event.getActionCommand();
    Object source = event.getSource();
//    System.out.println(cmd);
    if (cmd.equals("Neu       (Minies Auswahl rücksetzen)"))
      menuNeu_click(source, true);
    else if (cmd.equals("Öffnen"))
      menuOffnen_click(source, event);
    else if (cmd.equals("Speichern")) 
      menuSpeichern_click(source, event);
    else if (cmd.equals("Text-Bild Drucken"))
      menuDrucken_click(source, event);
    else if (cmd.equals("Text erstellen & Clipboard"))
      menuFertig_click(source, event, true);
    else if (cmd.equals("Text erstellen & Drucken"))
      menuFertig_click(source, event, false);
    else if (cmd.equals("Termine als ZIP exportieren"))
      menuKalenderExport_click();
    else if (cmd.equals("Miniplaner beenden"))
      menuSchliessen_click(source, event);
    else if (cmd.equals("Messenkalender"))
      menuMessen_click(source, event);
    else if (cmd.equals("Neu"))
      menuMinistranten_click(source, event);
    else if (cmd.equals("Ändern"))
      menuMinistranten_click(source, event);
    else if (cmd.equals("Löschen"))
      menuMinistranten_click(source, event);
    else if (cmd.equals(" Neu"))
      menuStandardMessen_click(source, event);
    else if (cmd.equals(" Löschen"))
      menuStandardMessen_click(source, event);
    else if (cmd.equals("Ansicht"))
      menuAnsicht_click(source, event);
    else if (cmd.equals("Rückgängig"))
      menuRuck_click(source, event);
    else if (cmd.equals("Autosave"))
      menuAutosave_click(source, event);
    else if (cmd.equals("Farbe normal"))
      menuFarbe_click(source, event);
    else if (cmd.equals("nur Weihrauch"))
      menuFarbe_click(source, event);
    else if (cmd.equals("ohne Weihrauch"))
      menuFarbe_click(source, event);
    else if (cmd.equals("Minis nach Alter auflisten"))
      menuAlter_click(source, event);
    else if (cmd.equals("Einstellungen speichern"))
      Miniplaner_closing(false);
    else if (cmd.equals("Hilfe"))
      menuHilfe_click(source, event);
  }

  /**
   * Timer Emulation (es wird nur den Zeit-Abstand nach start() gemessen)
   */
  /*--------------------------------------------------------------------------*/
  class MyTimer     {
  /*--------------------------------------------------------------------------*/
    long timeri = 0;                      /* Timer Intervall in Millisekunden */
    long start = 0;                       /* Start-Zeit                       */
    boolean enabled = false;              /* Timer gestartet / gestoppt       */
    
    /*========================================================================*/
    public MyTimer()    {
    /*========================================================================*/
      this.timeri = 0;                    /* Timer Intervall in Millisekunden */
      this.start = 0;                     /* Start-Zeit                       */
      this.enabled = false;               /* Timer gestartet / gestoppt       */	
    }
    /*========================================================================*/
    public int getInterval() {
    /*========================================================================*/
      return (int)timeri;
    }
    /*========================================================================*/
    public boolean getEnabled() {
    /*========================================================================*/
      return enabled;
    }
    /*========================================================================*/
    public void setInterval(int timeri)    {
    /*========================================================================*/
      this.timeri = (long)timeri;
    }
    /*========================================================================*/
    public void start()    {
    /*========================================================================*/
      Date startdate = new Date();
      start = startdate.getTime();
      enabled = true;                   /* Timer gestartet                    */
    }
    /*========================================================================*/
    public void stop()    {
    /*========================================================================*/
      enabled = false;                   /* Timer gestoppt                    */
    }
    /*========================================================================*/
    public boolean isElapsedTime()    {
    /*========================================================================*/
      if (enabled != true)
        return (false);                              /* Timer gestoppt        */
      Date aktdate = new Date();
      long aktime = aktdate.getTime();
      if (aktime > (start + timeri))
        return (true);                               /* Zeit abgelaufen       */
      return (false);                                /* Zeit nicht abgelaufen */
    }
  }
  
   /**
    * Fenster schließen und Programm beenden
    */
  /*--------------------------------------------------------------------------*/
  public class MyClosing extends WindowAdapter {
  /*--------------------------------------------------------------------------*/
    private boolean exitSystem;
 
    /*========================================================================*/
    public MyClosing(boolean exitSystem)    {
    /*========================================================================*/
      this.exitSystem = exitSystem;
    }
    
    /*========================================================================*/ 
    public void windowClosing(WindowEvent event)  {
    /*========================================================================*/
      Miniplaner_closing(true);
      event.getWindow().setVisible(false);
      event.getWindow().dispose();
      if (exitSystem) {
        System.exit(0);
      }
    }
  } 
  
   /**
    * Filter-Class für FileDialog (in Windows wird nicht aufgerufen (Bug in Windows!!))
    */
  /*--------------------------------------------------------------------------*/
  public class DirFilter implements FilenameFilter  {
  /*--------------------------------------------------------------------------*/
	private String muster;
	
	/*========================================================================*/
	public DirFilter(String muster)  {
	/*========================================================================*/
	  this.muster = muster;
	}
	/*========================================================================*/
	public boolean accept(File dir, String name) {
	/*========================================================================*/
	  return name.indexOf(muster) != -1;
	}
  }
  
  /**
   * Main Klasse (Start-Klasse)
   */
  /*========================================================================*/ 
  public static void main(String[] args)   {
  /*========================================================================*/
    Miniplaner frame = new Miniplaner();
    frame.setVisible(true);
    frame.offerDesktopLauncher();
    frame.checkForUpdates();
  } 

  private void offerDesktopLauncher() {
    try {
      Preferences preferences = Preferences.userNodeForPackage(Miniplaner.class);
      int skipCount = preferences.getInt(DESKTOP_LAUNCHER_SKIP_COUNT, 0);
      if (skipCount > 0) {
        preferences.putInt(DESKTOP_LAUNCHER_SKIP_COUNT, skipCount - 1);
        return;
      }

      Path applicationDirectory = new File(getApplicationDirectory()).toPath();
      Path launcher = StartupLauncher.getDesktopLauncherPath(applicationDirectory);
      if (Files.exists(launcher))
        return;

      Object[] choices = {
          "Auf dem Desktop anlegen",
          "Nein",
          "Die nächsten 10 Starts nicht mehr anzeigen"
      };
      int choice = JOptionPane.showOptionDialog(this,
          "Möchten Sie eine Startdatei für den Miniplaner auf dem Desktop ablegen?",
          "Miniplaner starten",
          JOptionPane.DEFAULT_OPTION,
          JOptionPane.QUESTION_MESSAGE,
          null,
          choices,
          choices[0]);
      if (choice == 0) {
        if (!StartupLauncher.createOnDesktop(applicationDirectory))
          JOptionPane.showMessageDialog(this,
              "Die Startdatei ist inzwischen bereits vorhanden.",
              "Startdatei vorhanden",
              JOptionPane.INFORMATION_MESSAGE);
      } else if (choice == 2) {
        preferences.putInt(DESKTOP_LAUNCHER_SKIP_COUNT, 10);
      }
    } catch (IOException | SecurityException fehler) {
      JOptionPane.showMessageDialog(this,
          "Die Desktop-Startdatei konnte nicht angeboten oder angelegt werden:"
              + lineSeparator + fehler.getMessage(),
          "Fehler",
          JOptionPane.ERROR_MESSAGE);
    }
  }

  private void checkForUpdates() {
    new SwingWorker<String, Void>() {
      protected String doInBackground() throws IOException {
        HttpURLConnection connection =
            (HttpURLConnection) new URL(LATEST_RELEASE_API).openConnection();
        connection.setConnectTimeout(3000);
        connection.setReadTimeout(3000);
        connection.setRequestProperty("Accept", "application/vnd.github+json");
        connection.setRequestProperty("User-Agent", "Miniplaner/" + VERSION);
        try {
          int status = connection.getResponseCode();
          if (status != HttpURLConnection.HTTP_OK)
            throw new IOException("GitHub antwortete mit HTTP " + status);

          StringBuilder response = new StringBuilder();
          try (BufferedReader reader = new BufferedReader(
              new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null)
              response.append(line);
          }

          Matcher matcher = RELEASE_TAG_PATTERN.matcher(response);
          if (!matcher.find())
            throw new IOException("Die GitHub-Release-Antwort enthält keinen Versions-Tag.");
          return matcher.group(1);
        } finally {
          connection.disconnect();
        }
      }

      protected void done() {
        try {
          String latestTag = get();
          String latestVersion = latestTag.replaceFirst("^[vV]", "");
          if (compareVersions(latestVersion, VERSION) > 0) {
            Object[] choices = {
                "Jetzt automatisch aktualisieren",
                "Release-Seite öffnen",
                "Später"
            };
            int choice = JOptionPane.showOptionDialog(Miniplaner.this,
                "Version " + latestTag + " ist verfügbar (installiert: " + VERSION + ")."
                    + lineSeparator
                    + "Das Update ersetzt die Programmquellen; persönliche Daten bleiben erhalten."
                    + lineSeparator
                    + "Zum Anwenden müssen Sie danach neu starten.",
                "Update verfügbar",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                choices,
                choices[2]);
            if (choice == 0)
              downloadUpdate(latestTag);
            else if (choice == 1)
              openReleasePage();
          }
        } catch (InterruptedException fehler) {
          Thread.currentThread().interrupt();
          System.err.println("Versionsprüfung wurde unterbrochen: " + fehler.getMessage());
        } catch (java.util.concurrent.ExecutionException fehler) {
          System.err.println("Versionsprüfung fehlgeschlagen: " + fehler.getCause().getMessage());
        }
      }
    }.execute();
  }

  private void downloadUpdate(final String releaseTag) {
    new SwingWorker<Void, Void>() {
      protected Void doInBackground() throws IOException {
        File dataDirectory = new File(mypathstring);
        File binDirectory = dataDirectory.getParentFile();
        File projectRoot = binDirectory == null ? null : binDirectory.getParentFile();
        if (projectRoot == null)
          throw new IOException("Das Programmverzeichnis konnte nicht bestimmt werden.");
        MiniplanerUpdater.install(releaseTag, projectRoot.toPath());
        return null;
      }

      protected void done() {
        try {
          get();
          JOptionPane.showMessageDialog(Miniplaner.this,
              "Die Programmquellen wurden auf " + releaseTag + " aktualisiert."
                  + lineSeparator
                  + "Ihre persönlichen Daten wurden nicht verändert."
                  + lineSeparator
                  + "Bitte schließen Sie den Miniplaner und starten Sie ihn erneut.",
              "Update installiert",
              JOptionPane.INFORMATION_MESSAGE);
        } catch (InterruptedException fehler) {
          Thread.currentThread().interrupt();
          JOptionPane.showMessageDialog(Miniplaner.this,
              "Das Update wurde unterbrochen: " + fehler.getMessage(),
              "Update fehlgeschlagen",
              JOptionPane.ERROR_MESSAGE);
        } catch (java.util.concurrent.ExecutionException fehler) {
          Throwable ursache = fehler.getCause();
          JOptionPane.showMessageDialog(Miniplaner.this,
              "Das Update konnte nicht installiert werden:"
                  + lineSeparator + ursache.getMessage(),
              "Update fehlgeschlagen",
              JOptionPane.ERROR_MESSAGE);
        }
      }
    }.execute();
  }

  private void openReleasePage() {
    try {
      if (!Desktop.isDesktopSupported())
        throw new UnsupportedOperationException("Desktop-Browser wird nicht unterstützt.");
      Desktop.getDesktop().browse(URI.create(RELEASES_URL));
    } catch (IOException | UnsupportedOperationException | SecurityException fehler) {
      JOptionPane.showMessageDialog(this,
          "Die Release-Seite konnte nicht geöffnet werden:" + lineSeparator
              + fehler.getMessage(),
          "Fehler",
          JOptionPane.ERROR_MESSAGE);
    }
  }

  private static int compareVersions(String first, String second) {
    String[] firstParts = first.split("\\.");
    String[] secondParts = second.split("\\.");
    for (int i = 0; i < Math.max(firstParts.length, secondParts.length); i++) {
      int firstPart = i < firstParts.length ? Integer.parseInt(firstParts[i]) : 0;
      int secondPart = i < secondParts.length ? Integer.parseInt(secondParts[i]) : 0;
      if (firstPart != secondPart)
        return Integer.compare(firstPart, secondPart);
    }
    return 0;
  }
  
  /**
   * Erzeugung kömischer Sprüche zu Beginn
   */
  /*========================================================================*/
  private void doofeSprueche()   {
  /*========================================================================*/
    try {                                         /* Sicherheits try-catch */
      double zuf = Math.random();
      if (zuf < 0.39)  {
        if (zuf < 0.01)
          JOptionPane.showMessageDialog(this,
              "Gedenke, den Cristoforo zu ehren." + lineSeparator +
              "(Dekalog,Exodus 20)",
              "Äußerst wichtige Weisheit", JOptionPane.WARNING_MESSAGE);
        else if (zuf < 0.02)
          JOptionPane.showMessageDialog(this,
              "Ministrant [lat.], Meßdiener, im kath. Gottesdienst dem Priester am Altar zur Hand gehender Laie (meist Knabe, heute auch Mädchen)" + lineSeparator + 
              "(Bertelsmann Universallexikon 1989)",
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.03)
          JOptionPane.showMessageDialog(this,
              "Hesterno fetere mero qui credit Acerram\r   fallitur: in lucem semper Acerra bibit." + lineSeparator + "(Martial,Epigr. I 28)",
              "Weisheit" , JOptionPane.INFORMATION_MESSAGE);
         else if (zuf < 0.04)
           JOptionPane.showMessageDialog(this,
               "Ups" + lineSeparator + 
               "(Donald,Lustiges Taschenbuch 241,S. 9,Bild 3)",
               "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.05)
          JOptionPane.showMessageDialog(this,
              "Gerade der völkisch Eingestellte hätte die heilige Verpflichtung, jeder in seiner eigenen Konfession dafür zu sorgen," + lineSeparator + 
              " dass man nicht nur immer äußerlich von Gottes Willen redet, sondern auch tatsächlich Gottes Willen erfülle und Gottes Werk nicht schänden lasse." + lineSeparator + 
              "(Adolf Hitler,Mein Kampf, S. 630, Konfessionelle Zwietracht)",
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.06)
          JOptionPane.showMessageDialog(this,
              "Wer den Vater achtet, wird lange leben." + lineSeparator + 
              "(Jesus Sirach 3,6)",
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.07)
          JOptionPane.showMessageDialog(this,
              "Besser im Winkel auf dem Dach wohnen als mit einem zänkischen Weibe zusammen in einem Hause." + lineSeparator + 
              "(Sprüche 21,9)",
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.08)
          JOptionPane.showMessageDialog(this,
              "Geh hin zur Ameise, du Fauler, sieh an ihr Tun und lerne von ihr!" + lineSeparator + 
              "(Sprüche 6,6)",
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.09)
          JOptionPane.showMessageDialog(this,
              "Und ich sah den Himmel aufgetan; und siehe ein weißes Pferd. Und der darauf saß, hieß: Treu und Wahrhaftig, und er richtet und kämpft mit Gerechtigkeit." + lineSeparator + 
              "Und seine Augen sind wie eine Feuerflamme, und auf seinem Haupt sind viele Kronen; und er trug einen Namen geschrieben, den niemand kannte außer er selbst." + lineSeparator + 
              "Und er war angetan mit einem Gewand, das mit Blut getränkt war, und sein Name ist: Das Wort Gottes." + lineSeparator + 
              "Und ihm folgte das Heer des Himmels auf weißen Pferden, angetan mit weißem reinem Leinen." + lineSeparator + 
              "Und aus seinem Munde ging ein scharfes Schwert, dass er damit die Völker schlage;" + lineSeparator + 
              "und er wird sie regieren mit einem eisernen Stabe; und er tritt die Kelter, voll vom Wein des grimmigen Zornes Gottes, des Allmächtigen," + lineSeparator + 
              "und er trägt einen Namen geschrieben auf seinem Gewand und auf seiner Hüfte: König aller Könige und Herr aller Herren." + lineSeparator + 
              "(Offenbarung 19,11 - 16)",
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.10)
          JOptionPane.showMessageDialog(this,
              "Denn es ist genug, dass ihr die vergangene Zeit zugebracht habt nach heidnischem Willen," + lineSeparator +
              "als ihr ein Leben führtet in Ausschweifung, Begierden, Trunkenheit, Fresserei, Sauferei und greulichem Götzendienst." + lineSeparator + 
              "(1.Petrus 4,3)",
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.11)
          JOptionPane.showMessageDialog(this,
              "Subba dass'z da warts" + lineSeparator + 
              "(Markus F.)", 
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.12)
          JOptionPane.showMessageDialog(this,
              "Ministrant: (m, eccl.) server" + lineSeparator + 
              "(Langenscheidts Handwörterbuch Englisch, 5. Auflage, S. 1168)",
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.13)
          JOptionPane.showMessageDialog(this,
              "Zwei Nullen begegnen in der Wüste zwei Achten.\"Du\", sagt die eine Null zur anderen, \"Wie können die in dieser Hitze einen Gürtel tragen?\"" + lineSeparator + 
              "(Aus: KinderSpass, erschienen 1990 im Velber Verlag)", 
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.14)
          JOptionPane.showMessageDialog(this,
              "Eine schöne Handschrift ist der Schlüssel zum Erfolg." + lineSeparator + 
              "Ist sie nicht zu entziffern, ein Zeichen von Gelehrsamkeit. Beispiel: Rezepte von Ärzten." + lineSeparator +
              "(Gustave Flaumbert, Dictionnaire des idées recues, übersetzt von Monika Petzenhäuser im Goldmann Verlag unter \"Wörterbuch der Gemeinplätze\")",
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.15)
          JOptionPane.showMessageDialog(this,
              "Zitronengelber Wulstling (Amanita citrina)" + lineSeparator + 
              "Der auch gelblicher Knollenblätterpilz genannte Wulstling gehört zu den regelmäßigen Bewohnern des herbstlichen Waldes;" + lineSeparator + 
              "allerdings muß der Boden einen gewißen Säuregrad aufweisen." + lineSeparator + 
              "Als Symbiosepartner sind ihm alle bestandbildenden Baumarten recht." + lineSeparator + 
              "Der Hut kann von Hellzitronengrün über Gelbgrün bis weiß gefärbt sein." + lineSeparator + 
              "Die zahlreichen Hüllreste sind meist bräunlich getönt und ungleichmäßig über die klebrige Huthaut verteilt." + lineSeparator + 
              "Der weiße bis blaßgrünliche Stiel trägt eine häutige Manschette und ist an der Basis abgesetzt knollig verdickt." + lineSeparator + 
              "Wichtigstes Kennzeichen ist der starke Geruch nach austreibenden Kartoffeln." + lineSeparator + 
              "Um 1900 hielt man diesen in Wirklichkeit harmlosen, allenfalls roh schwach giftigen Wulstling für jenen Giftpilz," + lineSeparator + 
              "dem 90% aller tödlichen Vergiftungen zuzuschreiben waren." + lineSeparator +
              "(Pilze Mitteleuropas, Ein ADAC Buch, S. 129)",
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.16)
          JOptionPane.showMessageDialog(this,
              "So sieht also das Gesindel aus: Fleisch in Uniformen, Teiggesichter unter Hüten....sie waren so frech wie feige, sie kamen im Morgengrauen, auf leisen Limousinensohlen," + lineSeparator + 
              "sie scheuten die Auseinandersetzung und den Tag, sie kamen leise und wollten leise und wortlos verhaften," + lineSeparator + 
              "sie selbst besaßen keine Sprache und sie haßten nichts mehr, als die Sprache derer, die sie verhafteten." + lineSeparator + 
              "Ihr Haß auf die Sprache war der Grund, warum sie ihre eigene Stummheit nicht anders erlösen konnten als in den Schreien der Gefolterten...." + lineSeparator + 
              "Wie dumm von mir, dacht der Pfarrer, zu denken, ich schösse, um Gott zu züchtigen." + lineSeparator + 
              "Gott läßt mich schießen, weil er das Leben liebt. Der erste, der hereinkam, war einer von den Zivilisten." + lineSeparator + 
              "Helander schoß ihn sofort nieder....Er dachte jetzt daran, dass für die Fischer, die auf See geblieben waren, Tafeln in der Kirche hingen, auf denen der Name stand und darunter: In den Stiefeln gestorben." + lineSeparator + 
              "Wenn sie für mich eine solche Tafel aufhängen, dachte er, und beinahe lächelnd wünschte er es sich, dann müssen sie schreiben: Pfarrer Helander - In seinem einen Stiefel gestorben." + lineSeparator + 
              "Herrgott, erinnerte er sich plötzlich, die Schrift! Jetzt muss sie doch erscheinen, die Schrift auf der Wand meiner Kirche." + lineSeparator + 
              "Die Schrift, auf die ich mein Leben lang gewartet habe." + lineSeparator + 
              "Er wandte sich um und blickte auf die Wand, und während er die Schrift las, spürte er kaum, wie das Feuer in ihn eindrang, er dachte nur, ich bin lebendig, als die kleinen heißen Feuer in ihm brannten." + lineSeparator + 
              "Sie trafen ihn überall." + lineSeparator + 
              "(Alfred Andersch, Sansibar oder der letzte Grund, Diogenes Verlag, S.154-156)",
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.17)
          JOptionPane.showMessageDialog(this,
              "KAROLINE: (vor sich hin) Man hat halt oft so eine Sehnsucht in sich - aber dann kehrt man zurück mit gebrochenen Flügeln" + lineSeparator + 
              "und das Leben geht weiter, als wär man nie dabeigewesen " + lineSeparator + 
              "(Ödön van Horváth, Kasimir und Karoline, 114. Szene)",
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.18)
          JOptionPane.showMessageDialog(this,
              "KASIMIR: Träume sind Schäume." + lineSeparator + 
              "ERNA: Solange wir uns nicht aufhängen, werden wir nicht verhungern." + lineSeparator + 
              "(Stille)" + lineSeparator + 
              "KASIMIR: Du Erna -" + lineSeparator + 
              "ERNA: Was?" + lineSeparator + 
              "KASIMIR: Nichts." + lineSeparator + 
              "(Stille)" + lineSeparator + "(Ödön van Horváth, Kasimir und Karoline, 116. Szene)",
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.19)
          JOptionPane.showMessageDialog(this,
              "(Ein vermummter Herr tritt auf)" + lineSeparator + 
              "DER VERMUMMTE HERR (zu Melchior). Du bebst ja vor Hunger. Du bist gar nicht befähigt, zu urteilen. - (Zu Moritz.) Gehen Sie." + lineSeparator + 
              "MELCHIOR. Wer sind Sie?" + lineSeparator + 
              "DER VERMUMMTE HERR. Das wird sich weisen. (Zu Moritz.) Verschwinden Sie! - Was haben Sie hier zu tun! - Warum haben Sie denn den Kopf nicht auf?" + lineSeparator + 
              "MORITZ. Ich habe mich erschossen." + lineSeparator + 
              "DER VERMUMMTE HERR. Dann bleiben Sie doch, wo Sie hingehören. Dann sind Sie ja vorbei! Belästigen Sie uns hier nicht mit Ihrem Grabgestank." + lineSeparator + 
              "Unbegreiflich - sehen Sie doch nur Ihre Finger an. Pfui Teufel noch mal! Das zerbröckelt schon." + lineSeparator + 
              "MORITZ. Schicken Sie mich bitte nicht fort...." + lineSeparator + 
              "MELCHIOR. Sagen Sie mir endlich, wer Sie sind, oder nicht?!" + lineSeparator + 
              "DER VERMUMMTE HERR. Nein. - Ich mache dir den Vorschlag, dich mir anzuvertrauen. Ich würde fürs erste für dein Fortkommen sorgen." + lineSeparator + 
              "MELCHIOR. Sie sind - mein Vater?!" + lineSeparator + 
              "DER VERMUMMTE HERR. Würdest du deinen Herrn Vater nicht an der Stimme erkennen?" + lineSeparator + 
              "MELCHIOR. Nein." + lineSeparator + 
              "DER VERMUMMTE HERR. - Dein Herr Vater sucht Trost zur Stunde in den kräftigen Armen deiner Mutter. Ich erschließe dir die Welt." + lineSeparator + 
              "Deine momentane Fassungslosigkeit entspringt deiner miserablen Lage. Mit einem warmen Abendessen im Leib spottest du ihrer." + lineSeparator + 
              "(Frank Wedekind, Frühlings Erwachen, 3. Akt, 7. Szene)",
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.2)
        {
          JOptionPane.showMessageDialog(this,
              "Ich nutzte diesen Aufenthalt, um mich mit Steinen zum Lutschen zu versorgen." + lineSeparator + 
              "Es waren kleine Kiesel, aber ich nenne sie Steine." + lineSeparator + 
              "Ja, dieses Mal brachte ich einen bedeutenden Vorrat von ihnen zusammen." + lineSeparator + 
              "Ich verteilte sie gleichmäßig in meinen vier Taschen und lutschte sie nacheinander." + lineSeparator + 
              "Dadurch entstand ein Problem, das ich zunächst auf folgende Art löste:" + lineSeparator + 
              "Angenommen, ich hatte sechzehn Steine und vier davon in jeder meiner vier Taschen, nämlich in den zwei Taschen meiner Hose und den zweien meines Mantels." + lineSeparator + 
              "Wenn ich einen Stein aus der rechten Manteltasche nahm und in den Mund steckte, so ersetzte ich ihn in der rechten Manteltasche durch einen Stein aus der rechten Hosentasche," + lineSeparator + 
              "den ich durch einen Stein aus der linken Hosentasche ersetzte, den ich durch einen Stein aus der linken Manteltasche ersetzte," + lineSeparator + 
              "den ich wiederum durch den Stein in meinem Mund ersetzte, sobald ich mit dem Lutschen fertig war." + lineSeparator + 
              "Auf diese Weise befanden sich immer vier Steine in jeder meiner vier Taschen, aber nicht genau dieselben." + lineSeparator + 
              "Und wenn die Lust zu Lutschen mich wieder ankam, griff ich aufs neue in meine rechte Manteltasche und konnte sicher sein, dort nicht den gleichen Stein in die Hand zu bekommen wie das letzte Mal. " + lineSeparator + 
              "Und während des Lutschens nahm ich die neue Verteilung der Steine vor, wie ich gerade auseinandergesetzt habe. Und so fort. " + lineSeparator + 
              "Aber diese Lösung befriedigte mich nur zum Teil. Denn die Möglichkeit entging mir nicht, dass durch einen außerordentlichen Zufall es immer dieselben Steine sein könnten, die zirkulierten. " + lineSeparator + 
              "Und in diesem Fall würde ich durchaus nicht die sechzehn Steine einen nach dem anderen, sondern in Wirklichkeit immer dieselben vier nacheinander lutschen. " + lineSeparator + 
              "Aber ich schüttelte sie gut in meinen Taschen, vor und während des Lutschens, in der Hoffnung, alle Steine in den Kreislauf einzubeziehen, und erst dann schritt ich zu ihrer Verteilung von Tasche zu Tasche. " + lineSeparator + 
              "Aber das war nichts als ein Notbehelf, mit dem ein Mann wie ich sich nicht lange zufrieden geben konnte. " + lineSeparator + 
              "Ich machte mich also daran, eine andere Methode zu finden." + lineSeparator + 
              "Und zuallererst fragte ich mich, ob ich nicht besser daran täte, jeweils vier Steine auf einmal anstatt jedesmal je einen von einer Tasche in die andere zu bringen, " + lineSeparator + 
              "das heißt, während des Lutschens die drei Steine, die noch in meiner rechten Manteltasche waren, in die Hand zu nehmen und an ihre Stelle die vier aus meiner rechten Hosentasche" + lineSeparator + 
              "und an deren Stelle die vier aus meiner linken Hosentasche und an deren Stelle die vier aus meiner linken Manteltasche und an deren Stelle endlich die drei aus meiner rechten Manteltasche, " + lineSeparator + 
              "die in meiner Hand waren, nebst dem Stein, der sich in meinem Mund befand, wenn ich ihn fertig gelutscht hätte, zu setzen. " + lineSeparator + 
              "Ja, anfangs schien es mir so, als ob ich auf diese Weise zu einem besseren Ergebnis gelangen würde." + lineSeparator + 
              "Aber diese Ansicht mußte ich nach reiflicher Überlegung ändern und mir eingestehen, dass der Kreislauf der Steine in Gruppen von je vier genau auf das gleiche hinauslief wie ihr Kreislauf in Einheiten von je einem." + lineSeparator + 
              "Denn wenn ich auch sicher sein konnte, in der rechten Manteltasche jedesmal vier Steine zu finden, die von ihren unmittelbaren Vorgängern in dieser Tasche völlig verschieden waren, " + lineSeparator + 
              "so war die Möglichkeit nicht geringer geworden, " + 
              "dass mir innerhalb jeder Vierergruppe immer der gleiche Stein in die Hand kam und dass ich infolgedessen, " + lineSeparator + 
              "anstatt die sechzehn Steine nacheinander zu lutschen, wie ich es wollte," + lineSeparator + 
              "in Wirklichkeit nur immer die gleichen vier davon nacheinander lutschte.",
              "Weisheit, Teil 1", JOptionPane.INFORMATION_MESSAGE);
          JOptionPane.showMessageDialog(this,
              "Es war also nötig, an einem anderen Punkt als an der Art der Zirkulation anzusetzen. " + lineSeparator + 
              "Denn wie immer ich auch die Steine zirkulieren ließ, immer stieß ich auf den gleichen Zufallsfaktor. " + lineSeparator + 
              "Ganz offenbar konnte ich durch Vermehrung der Anzahl meiner Taschen gleichzeitig meine Chancen vermehren, meine Steine so zu benutzen, wie ich es beabsichtigte, " + lineSeparator + 
              "das heißt, einen nach dem anderen, bis der Vorrat erschöpft war. " + lineSeparator + 
              "Wenn ich zum Beispiel anstelle meiner vier Taschen acht Taschen gehabt hätte, so hätte der bösartigste Zufall es nicht verhindern können, " + lineSeparator + 
              "dass ich von meinen sechzehn Steinen wenigstens acht nacheinander lutschte. " + lineSeparator + 
              "Im Grunde hätte ich sechzehn Taschen nötig gehabt, um ganz beruhigt zu sein. " + lineSeparator + 
              "Und während einer langen Zeit kam ich nicht über die Schlußfolgerung hinaus, dass ich mindestens sechzehn Taschen haben müßte, jede mit ihrem besonderen Stein darin, " + lineSeparator + 
              "um das Ziel, das ich mir gesteckt hatte, zu erreichen - abgesehen von einem außerordentlichen Zufall. " + lineSeparator + 
              "Und wenn es auch denkbar war, die Zahl meiner Taschen zu verdoppeln, sei es nur dadurch, dass ich jede Tasche in zwei teilte, " + lineSeparator + 
              "nehmen wir an mit Hilfe einiger Sicherheitsnadeln, so schien es doch meine Fähigkeiten zu übersteigen, sie zu vervierfachen. " + lineSeparator + 
              "Und ich legte keinen Wert darauf, mich wegen einer halben Maßnahme anzustrengen. " + lineSeparator + 
              "Denn seitdem ich mich mit dieser Geschichte herumschlug, verlor ich allmählich den Sinn für das Maß und sagte mir: Entweder alles oder nichts. " + lineSeparator + 
              "Und wenn mir einen Augenblick lang der Gedanke vorschwebte, zwischen meinen Steinen und meinen Taschen ein ausgeglicheneres Verhältnis herzustellen, indem ich die Zahl der Steine " + lineSeparator +
              "verringerte und der Zahl der Taschen anglich, so doch nur einen Augenblick lang. Denn damit hätte ich meine Niederlage zugegeben. " + lineSeparator + 
              "Und während ich auf dem Strand saß, das Meer vor meinen Augen, betrachtete ich die sechzehn Steine, die ich vor mir ausgebreitet hatte, mit Wut und ratlosem Erstaunen. " + lineSeparator + 
              "Denn so schwer es mir fiel, mich in einem Stuhl oder Sessel niederzulassen, wegen meines steifen Beins, verstehen Sie, " + lineSeparator + 
              "so leicht war es mir, mich auf die Erde zu setzen, wegen meines steifen und wegen meines anderen Beins, das anfing, steif zu werden, denn es war ungefähr zu dieser Zeit, " + lineSeparator + 
              "dass sich an meinem guten Bein - gut in dem Sinne, dass es nicht steif war - Anzeichen des Steifwerdens bemerkbar machten. " + lineSeparator + 
              "Ich brauchte eine Stütze für die Kniekehle, Sie verstehen, und sogar für die ganze Länge des Beins brauchte ich den Boden als Stütze. " + lineSeparator + 
              "Und während ich so auf meine Steine blickte und mir über die Einsatzmöglichkeiten, die alle gleich mangelhaft waren, den Kopf zerbrach und viele Handvoll Sand zerdrückte, " + lineSeparator + 
              "so dass der Sand durch meine Finger rieselte und wieder auf den Strand fiel, jawohl, " + lineSeparator + 
              "während ich auf diese Weise meinen Geist und einen Teil meines Körpers beschäftigte und in Gang hielt, kam mir eines Tages auf einmal die erleuchtende Idee " + lineSeparator + 
              "dass ich vielleicht mein Ziel erreichen könne, ohne die Zahl meiner Taschen zu vermehren noch die meiner Steine zu verringern, indem ich einfach das Prinzip der Schichtung fallen ließe. " + lineSeparator + 
              "Diese Idee hob plötzlich in mir zu singen an wie ein Bibelvers aus Jesajas oder Jeremias, und ich brauchte einige Zeit, um ihre ganze Bedeutung zu erfassen; " + lineSeparator + 
              "und besonders das Wort Schichtung, das ich nicht kannte, blieb mir lange dunkel.",
              "Weisheit Teil 2", JOptionPane.INFORMATION_MESSAGE);
          JOptionPane.showMessageDialog(this,
              "Aber am Ende glaubte ich zu erraten, dass dieses Wort Schichtung nichts anderes und nichts besseres bezeichnen könne als die Verteilung der sechzehn Steine in vier Gruppen zu je vieren, " + lineSeparator + 
              "mit je einer Gruppe in jeder Tasche, und dass die Weigerung, eine andere Verteilung als diese ins Auge zu fassen, alle meine bisherigen Berechnungen verdorben " + lineSeparator + 
              "und das Problem wirklich unlösbar gemacht hatte. " + lineSeparator + 
              "Und dank dieser Auslegung, ob sie nun richtig war oder nicht, konnte ich endlich zu einer Lösung gelangen, einer Lösung, die gewiß nicht elegant war, aber handfest, handfest. " + lineSeparator + 
              "Inzwischen glaube ich gern, ja, ich glaube sogar sicher, dass es für dieses Problem andere Lösungen gab und sogar immer noch gibt, " + lineSeparator + 
              "die eben so handfest sind wie die gerade beschriebene, aber eleganter. " + lineSeparator + 
              "Und ich glaube auch, dass ich sie mit etwas mehr Verbissenheit, etwas mehr Beharrlichkeit selbst gefunden haben könnte. Aber ich war müde, müde, " + lineSeparator + 
              "und ich begnügte mich träge mit der ersten Lösung dieses Problems, die wirklich eine war." + lineSeparator + 
              "Und ohne die Stufen aufzuzählen und die Schrecken zu beschreiben, durch die ich hindurch mußte, bevor ich zu ihr gelangte, will ich sie enthüllen, " + lineSeparator + 
              "meine Lösung, in ihrer ganzen Abscheulichkeit. " + lineSeparator + 
              "Ich brauchte zum Beispiel, um zu starten, nur (nur!) sechs Steine in meine rechte Manteltasche zu tun, denn es ist immer diese Tasche, aus der die Zufuhr kommt, " + lineSeparator + 
              "und fünf in meine rechte Hosentasche und endlich fünf in meine linke Hosentasche, so ging die Rechnung auf: zweimal fünf plus sechs gleich sechzehn, " + lineSeparator + 
              "und keinen Stein - weil keiner übrig war -  in meine linke Manteltasche, " + lineSeparator + 
              "die für den Augenblick leer blieb, leer von Steinen natürlich, denn ihr ständiger Inhalt befand sich immer darin, zusammen mit einigem Durchgangsgut. " + lineSeparator + 
              "Denn wohin tat ich, glaubt ihr wohl, mein Gemüsemesser, meine Silbersachen, meine Hupe und das übrige, das ich noch nicht namentlich angegeben habe und vielleicht nie angeben werde? " + lineSeparator + 
              "Also. Jetzt kann ich anfangen zu lutschen. " + lineSeparator + 
              "Passen Sie gut auf. Ich nehme einen Stein aus meiner rechten Manteltasche, lutsche ihn, lutsche ihn nicht mehr, und stecke ihn in meine linke Manteltasche, die leer ist (von Steinen). " + lineSeparator + 
              "Ich nehme einen zweiten Stein aus meiner rechten Manteltasche, lutsche ihn und stecke ihn in meine linke Manteltasche. Und so fort, bis meine rechte Manteltasche leer ist, " + lineSeparator + 
              "abgesehen von ihrem ständigen und gelegentlichen Inhalt, und bis die sechs nacheinander gelutschten Steine in meine linke Manteltasche gekommen sind. " + lineSeparator + 
              "An diesem Punkt halte ich ein und konzentriere mich, denn es kommt darauf an, keine Dummheit zu begehen. Nun versehe ich meine rechte Manteltasche, " + lineSeparator + 
              "in der keine Steine mehr sind, mit den fünf Steinen aus meiner rechten Hosentasche, " + lineSeparator + 
              "die ich durch die fünf Steine aus meiner linken Hosentasche ersetze, die ich durch die sechs Steine aus meiner linken Manteltasche ersetze. Jetzt ist es so weit, " + lineSeparator + 
              "dass aufs neue keine Steine mehr in meiner linken Manteltasche sind, " + lineSeparator + 
              "während meine rechte Manteltasche wieder mit Steinen versehen ist, und zwar mit solchen von der richtigen Art, das heißt, mit anderen als denen, " + lineSeparator + 
              "die ich gerade gelutscht habe und die ich mich jetzt anschicke, " + lineSeparator + 
              "nacheinander zu lutschen und dann der Reihe nach in meine linke Manteltasche zu überführen, wobei ich die Gewißheit habe, " + lineSeparator +  
              "soweit man sie bei dieser Art von Ideen haben kann, dass ich nicht die gleichen Steine lutsche wie zuletzt, sondern andere.",
              "Weisheit Teil 3", JOptionPane.INFORMATION_MESSAGE);
          JOptionPane.showMessageDialog(this,
              "Und wenn meine rechte Manteltasche wieder leer ist (von Steinen), und die fünf gerade gelutschten Steine sich alle ohne Ausnahme in meiner linken Manteltasche befinden, " + lineSeparator + 
              "schreite ich dazu, die gleiche oder eine entsprechende Verteilung wie vorhin vorzunehmen, das heißt, ich versehe meine rechte Manteltasche, die wieder verfügbar ist, " + lineSeparator + 
              "mit den fünf Steinen aus meiner rechten Hosentasche, die ich durch die sechs Steine aus meiner linken Hosentasche ersetze, " + lineSeparator + 
              "die ich durch die fünf Steine aus meiner linken Manteltasche ersetze. " + lineSeparator + 
              "Und jetzt bin ich bereit, wieder von vorne anzufangen. " + lineSeparator + 
              "Muß ich fortfahren? Nein, denn es ist klar, dass am Ende des nächsten Kreislaufs von abwechselndem Lutschen und Umlagern die Anfangssituation wieder hergestellt sein wird, " + lineSeparator + 
              "das heißt, dass ich wieder die sechs ersten Steine in der Tasche, aus der die Zufuhr kommt, die fünf folgenden in der rechten Tasche meiner alten Hose " + lineSeparator + 
              "und endlich die letzten fünf in der linken Tasche der gleichen Hose haben werde und dass meine sechzehn Steine in tadelloser Ordnung hintereinander einmal gelutscht sein werden, " + lineSeparator + 
              "ohne dass ein einziger zweimal oder ein einziger nicht gelutscht worden wäre. Es ist wahr, dass ich beim Beginn der neuen Serie kaum darauf hoffen durfte, " + lineSeparator + 
              "meine Steine in der gleichen Reihenfolge wie beim erstenmal zu lutschen, und dass zum Beispiel der erste, siebente und zwölfte Stein des ersten Kreislaufs sehr wohl nur " + lineSeparator + 
              "der sechste, elfte und sechzehnte des zweiten Kreislaufs sein konnten, wenn man das Schlimmste annimmt. " + lineSeparator + 
              "Aber das war eine Unannehmlichkeit, die sich nicht vermeiden ließ. " + lineSeparator + 
              "Und wenn auch in den Kreisläufen als Ganzes genommen eine unentwirrbare Unordnung herrschen mußte, " + lineSeparator + 
              "so war ich wenigstens über den Ablauf innerhalb jedes einzelnen Kreislaufs unbesorgt, oder jedenfalls so weit, wie man es bei dieser Art Tätigkeit sein kann. " + lineSeparator + 
              "Denn damit in jedem Zyklus die Steine in derselben Reihenfolge in meinen Mund gelangten - und Gott weiß, wieviel Wert ich darauf legte -  " + lineSeparator + 
              "hätte ich entweder sechzehn Taschen haben oder die Steine numerieren müssen. " + lineSeparator + 
              "Und ehe ich noch weitere zwölf Taschen anlegte oder die Steine numerierte, begnügte ich mich lieber mit der durchaus relativen Beruhigung, " + lineSeparator + 
              "die ich während des Ablaufs jedes einzelnen Kreislaufs empfand. " + lineSeparator + 
              "Denn mit der Numerierung der Steine war es nicht getan; ich hätte mich auch jedesmal, wenn ich einen Stein in den Mund steckte, " + lineSeparator + 
              "an die richtige Zahl erinnern und in meinen Taschen nach dem betreffenden Stein suchen müssen. " + lineSeparator + 
              "Das hätte mir den Appetit auf Steine sehr bald genommen. Denn ich wäre nie sicher davor gewesen, mich zu täuschen, es sei denn, dass ich meine Steine jedesmal, " + lineSeparator + 
              "wenn ich sie lutschte, in eine Liste eingetragen hätte. Dazu hielt ich mich nicht für fähig. " + lineSeparator + 
              "Nein, als die einzig vollkommene Lösung mußten die sechzehn gleichmäßig angeordneten Taschen, jede mit einem Stein darin, gelten.",
              "Weisheit Teil 4", JOptionPane.INFORMATION_MESSAGE);
          JOptionPane.showMessageDialog(this,
              "Dann waren weder Zahlen noch Nachdenken nötig, sondern es genügte, während ich einen bestimmten Stein lutschte, jeden der fünfzehn anderen von einer Tasche in die nächste zu verlegen " + lineSeparator + 
              "- eine etwas heikle, aber meine Fähigkeiten nicht übersteigende Arbeit - und immer in dieselbe Tasche zu greifen, wenn ich Lust zum Lutschen bekam. " + lineSeparator + 
              "Auf diese Weise wäre ich nicht nur über den Ablauf jedes einzelnen Zyklus, sondern auch über die Zyklen im ganzen beruhigt gewesen, selbst wenn sie nie ein Ende genommen hätten. " + lineSeparator + 
              "Aber wenn auch meine eigene Lösung unvollkommen war, so erfüllte es mich doch mit Befriedigung, jawohl, mit ziemlicher Befriedigung, sie ganz allein gefunden zu haben. " + lineSeparator + 
              "Sie war vielleicht weniger handfest, als ich in der ersten Entdeckerfreude geglaubt hatte, aber ihr Mangel an Eleganz blieb unangetastet. " + lineSeparator + 
              "Und sie war nach meiner Meinung vor allem deswegen unelegant, weil die ungleiche Verteilung der Steine mich physisch belastete. " + lineSeparator + 
              "Es ist wahr, dass eine Art von Gleichgewicht sich in einem bestimmten Moment herstellte, nämlich am Anfang jedes Zyklus, " + lineSeparator + 
              "das heißt, nach dem dritten und vor dem vierten Lutschvorgang, aber das dauerte nur einen Augenblick. " + lineSeparator + 
              "Und während der übrigen Zeit fühlte ich das Gewicht der Steine, das mich bald nach rechts, bald nach links zog. Als ich das Schichtungsprinzip aufgab, " + lineSeparator + 
              "gab ich mehr auf als ein Prinzip, ich entsagte einem physischen Bedürfnis. " + lineSeparator + 
              "Aber die Steine in der beschriebenen Art zu lutschen, keineswegs gleichgültig wie, sondern mit Methode, war auch ein physisches Bedürfnis, glaube ich. " + lineSeparator + 
              "Es standen sich also zwei physische Bedürfnisse gegenüber, die miteinander unvereinbar waren. " + lineSeparator + 
              "Solche Sachen kommen vor. Aber im Grunde machte ich mir nicht das geringste daraus, kein Gleichgewicht zuhaben und nach rechts oder nach links, " + lineSeparator + 
              "nach vorne oder nach hinten gezogen zu werden, wie es mir auch vollkommen gleich war, ob ich jedesmal einen anderen Stein oder immer denselben lutschte, und sei es von einer Ewigkeit zur anderen. " + lineSeparator + 
              "Denn sie hatten alle genau denselben Geschmack. Und wenn ich sechzehn davon gesammelt hatte, so nicht, um sie auf die eine oder andere Art als Ballast zu benutzen " + lineSeparator + 
              "oder sie der Reihe nach zu lutschen, sondern einfach, um einen kleinen Vorrat zu haben, um nicht ohne Steine zu sein. Aber eigentlich scherte ich mich nicht darum, ohne Steine zu sein; " + lineSeparator + 
              "wenn ich keine mehr hätte, dann hätte ich eben keine mehr und würde mich deswegen nicht schlechter fühlen, oder kaum. Und die Lösung, die ich endgültig annahm, war, " + lineSeparator + 
              "alle meine Steine in die Luft zu werfen, mit Ausnahme von einem, den ich bald in der einen, bald in der anderen Tasche aufbewahrte und den ich natürlich in kürzester Zeit verlor " + lineSeparator + 
              "oder wegwarf oder verschenkte oder hinunterschluckte." + lineSeparator + 
              "(Samuel Beckett, Molloy, suhrkamp Taschenbuch, 3. Auflage, S. 81-87)",
              "Weisheit Teil 5", JOptionPane.INFORMATION_MESSAGE);
        }
        else if (zuf < 0.21)
          JOptionPane.showMessageDialog(this,
              "KRAK! WUUUUUSCH!" + lineSeparator + 
              "ZWANG!" + lineSeparator + 
              "RENN! TRAMPEL! KEUCH!" + lineSeparator + 
              "KLUNK! RIIIIIP!!" + lineSeparator + 
              "RUUUTSCH!" + lineSeparator + 
              "JUUU-CHUUUY! WOOOOO! YIII-HIII!" + lineSeparator + 
              "DOINK!" + lineSeparator + 
              "BEISS! GRAPSCH!" + lineSeparator + 
              "PLOP!" + lineSeparator + 
              "FWAP!" + lineSeparator + 
              "BLINK!" + lineSeparator + 
              "KRAK!" + lineSeparator + 
              "WIIIP!" + lineSeparator + 
              "KRAPOFF!" + lineSeparator + 
              "BOIIIING! RIIIIIIP!" + lineSeparator + 
              "\"AAAAAAHHHHHHH!!!!\"" + lineSeparator + 
              "KRAK!!" + lineSeparator + 
              "SCHEPPER!!!" + lineSeparator + 
              "KA-BUUUUUUMMM!!!!" + lineSeparator + 
              "\"HIIIII-HIIIII-HIIIII!\" SCHLITZ!" + lineSeparator + 
              "Ende" + lineSeparator + 
              "(ITCHY & SCRATCHY \"DAS SPIEL DER SCHMERZEN\", in Simpsons Comics schlagen zurück!, Dino Comics)",
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.22)
          JOptionPane.showMessageDialog(this,
              "Genauere Top-Quark-Masse" + lineSeparator + 
              "Die internationale DZero-Kollaboration am amerikanischen Fermilab hat die Masse des Top-Quarks M(t) mit noch größerer Präzision bestimmt. " + lineSeparator + 
              "Demnach beträgt der Mittelwert von M(t) nun 178,0+-4,3GeV/c*c. M(t) schränkt den Wert für die Masse des hypothetischen Higgs-Bosons ein. " + lineSeparator + 
              "Der wahrscheinlichste Wert hierfür liegt nun bei 96 bis 117 GeV/c*c, die Obergrenze verschiebt sich von 219 auf 251 GeV/c*c." + lineSeparator + 
              "(Physik Journal, Juli 2004, Seite 20)", 
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.23)
          JOptionPane.showMessageDialog(this,
              "Tag für Tag, seit meiner Einlieferung in dieses Gefängnis, das noch zu beschreiben sein wird, sage ich es, schwöre ich es und fordere Whisky, " + lineSeparator + 
              "ansonst ich jede weitere Aussage verweigere. " + lineSeparator + 
              "Denn ohne Whisky, ich hab's ja erfahren, bin ich nicht ich selbst, sondern neige dazu, allen möglichen guten Einflüssen zu unterliegen und eine Rolle zu spielen, " + lineSeparator + 
              "die ihnen so passen möchte, aber nichts mit mir zu tun hat, und da es jetzt in meiner unsinnigen Lage " + lineSeparator + 
              "(sie halten mich für einen verschollenen Bürger ihres Städtchens!) einzig und allein darum geht, mich nicht beschwatzen zu lassen " + lineSeparator + 
              "und auf der Hut zu sein gegenüber allen ihren freundlichen Versuchen, mich in eine fremde Haut zu stecken, unbestechlich zu sein bis zur Grobheit, " + lineSeparator + 
              "ich sage: da es jetzt einzig und allein darum geht, niemand anders zu sein als der Mensch, der ich in Wahrheit leider bin, so werde ich nicht aufhören, " + lineSeparator + 
              "nach Whisky zu schreien, sooft sich jemand meiner Zelle nähert. " + lineSeparator + 
              "Übrigens habe ich bereits vor Tagen melden lassen, es brauche nicht die allererste Marke zu sein, immerhin eine trinkbare, ansonst ich eben nüchtern bleibe, " + lineSeparator + 
              "und dann können sie mich verhören, wie sie wollen, es wird nichts dabei herauskommen, zumindest nichts Wahres." + lineSeparator + 
              "(Max Frisch, Stiller, S.9, suhrkamp taschenbuch)",
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.24)
          JOptionPane.showMessageDialog(this,
              "Plötzlich, irgendeiner hat angefangen, spielen sie Fußball mit einer rohen Kartoffel; " + lineSeparator + 
              "es kommt zu einigen flotten Kombinationen, bis unser Oberwärter, ein sehr korrekter Mann, " + lineSeparator + 
              "der aufs persönlichste beleidigt ist, wann immer sich etwas Unkorrektes ereignet, die Kartoffel endlich erwischt. " + lineSeparator + 
              "Alle Mann halt! Ernste Fage: woher die Kartoffel? Wir schweigen im Kreis, grinsen. " + lineSeparator + 
              "Der Oberwärter, die geschundene Kartoffel in der Hand, schreitet von Mann zu Mann, Aug in Auge. " + lineSeparator + 
              "Jeder zuckt die Achsel. Der Oberwärter hat den Augenblick versäumt, die Kartoffel einfach wegzuwerfen; " + lineSeparator + 
              "gegen seinen Wunsch ist die Sache plötzlich wichtig geworden, grundsätzlich." + lineSeparator + 
              "(Max Frisch, Stiller, S. 20f, suhrkamp taschenbuch)",
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.25)
          JOptionPane.showMessageDialog(this,
              "Für eine beliebige endliche Menge {p1,...,pr} von Primzahlen sei n := p1*p2*...*pr + 1 und p ein Primteiler von n. " + lineSeparator + 
              "Wir sehen, dass p von allen pi verschieden ist, da sonst p sowohl die Zahl n als auch das Produkt p1*p2*...*pr teile würde, somit auch die 1, was nicht sein kann. " + lineSeparator + 
              "Eine endliche Menge {p1,...,pr} kann also niemals die Menge aller Primzahlen sein." + lineSeparator + 
              "Euklids Beweis, dass es unendlich viele Primzahlen gibt. " + lineSeparator + 
              "(aus: Das BUCH der Beweise, von Martin Aigner, Günter M. Ziegler, 2. Auflage, erschienen im Springer Verlag Berlin Heidelberg 2004)",
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.26)
          JOptionPane.showConfirmDialog(this,
              "Hat Dir heute eigentlich schon einer gesagt, wie gut Du wieder ausschaust?",
              "Umwerfend", JOptionPane.YES_NO_OPTION);
        else if (zuf < 0.27)
          JOptionPane.showMessageDialog(this,
              "ohne Worte",
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.28)
          JOptionPane.showMessageDialog(this,
              "Es gibt drei Arten, Weisheit zu erlernen:" + lineSeparator + 
              "Durch Reflektion, das ist am nobelsten," + lineSeparator + 
             "durch Imitation, das ist am einfachsten" + lineSeparator + 
               "und durch Erfahrung, das ist am bittersten." + lineSeparator + 
              "(Konfuzius)",
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.29)
          JOptionPane.showMessageDialog(this,
              "Tequila Sunrise" + lineSeparator + 
              "zerstoßenes Eis" + lineSeparator + 
              "3 cl Tequila" + lineSeparator + 
              "1 cl Grenadine" + lineSeparator + 
              "2 Spritzer Zitronensaft" + lineSeparator + 
              "6 cl Orangensaft" + lineSeparator + 
              "Im Longdrink-Glas: Eis einfüllen, Tequila, Grenadine und Zitronensaft darüber geben, mit Orangensaft auffüllen, umrühren." + lineSeparator + "(\"Ich helf Dir kochen\" S.457 von Hedwig Maria Stuber, 39. Auflage, Sonderausgabe, 2004, BLV Verlagsgesellschaft mbH)" + lineSeparator + 
              "(Anm. d. Verf.: Dilettantin: Die Grenadine darf natürlich erst nach dem Umrühren zugegeben werden, um einen interessanten Farbverlauf zu gewährleisten. " + lineSeparator + 
              "Da Tequila Sunrise stets mit Strohhalmen serviert wird, kann der Gast das Einrühren der Grenadine selbst besorgen.)",
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.3)
          JOptionPane.showMessageDialog(this,
              "Artikel 1" + lineSeparator + 
              "(1) Bayern ist ein Freistaat." + lineSeparator + 
              "(2) Die Landesfarben sind Weiß und Blau." + lineSeparator + 
              "(3) Das Landeswappen wird durch Gesetz bestimmt." + lineSeparator + 
              "Verfassung des Freistaates Bayern mit den Änderungen durch die Gesetze bis einschließlich vom 20. Februar 1998",
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.31)
          JOptionPane.showMessageDialog(this,
              "Kommt ein Pferd in die Bar. Fragt der Barkeeper: \"Warum machen Sie denn so ein langes Gesicht?\"" + lineSeparator + 
              "(Klassiker / Volksmund)",
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.32)
          JOptionPane.showMessageDialog(this,
              "Mal verliert man, und mal gewinnen die anderen." + lineSeparator + 
              "(Otto Rehagel)", 
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.33)
          JOptionPane.showMessageDialog(this,
              "Bei einem Fußballspiel verkompliziert sich allerdings alles durch die Anwesenheit der gegnerischen Mannschaft." + lineSeparator +
              "(Jean Paul Sartre)",
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.34)
          JOptionPane.showMessageDialog(this,
              "Ihr seid alle durch den Glauben Söhne Gottes in Christus Jesus. " + lineSeparator + 
              "Denn ihr alle, die ihr auf Christus getauft seid, habt Christus (als Gewand) angelegt. " + lineSeparator + 
              "Es gibt nicht mehr Juden und Griechen, nicht Sklaven und Freie, nicht Mann und Frau: denn ihr alle seid \"einer\" in Christus Jesus." + lineSeparator +
              "(Gal 3, 26-28)",
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.35)
          JOptionPane.showMessageDialog(this,
              "Der endgültige Sieg über den Satan." + lineSeparator + 
              "Wenn die tausend Jahre vollendet sind, wird der Satan aus seinem Gefängnis freigelassen werden. " + lineSeparator + 
              "Er wird ausziehen, um die Völker an den vier Ecken der Erde, den Gog und den Magog, zu verführen und sie zusammenzuholen für den Kampf; " + lineSeparator + 
              "sie sind so zahlreich wie die Sandkörner am Meer. " + lineSeparator + 
              "Sie schwärmten aus über die weite Erde und umzingelten das Lager der Heiligen und Gottes geliebte Stadt. " + lineSeparator + 
              "Aber Feuer fiel vom Himmel und verzehrte sie. " + lineSeparator + 
              "Und der Teufel, ihr Verführer, wurde in den See von brennendem Schwefel geworfen, wo auch das Tier und der falsche Prophet sind. " + lineSeparator + 
              "Tag und Nacht werden sie gequält in alle Ewigkeit." + lineSeparator +
              "(Offb 20, 7-10)",
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.36)
          JOptionPane.showMessageDialog(this,
              "\"als wie\" ist immer falsch.",
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.37)
          JOptionPane.showMessageDialog(this,
              "Denn er hat seinen Engeln befohlen," + lineSeparator + 
              "dass sie dich behüten auf allen deinen Wegen," + lineSeparator + 
              "dass sie dich auf den Händen tragen" + lineSeparator + 
              "und du deinen Fuß nicht an einen Stein stoßest." + lineSeparator + 
              "(Psalm 91, 11f)",
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.38)
          JOptionPane.showMessageDialog(this,
              "haben" + lineSeparator + 
              "(Luk 1,1, zweites Wort in der Übersetzung der Gideons Auflage 2000/1)",
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        else if (zuf < 0.39)
          JOptionPane.showMessageDialog(this,
              "All ihr Dürstenden, kommt zum Wasser," + lineSeparator + 
              "kommt und trinkt mit Freuden!" + lineSeparator + 
              "(Peter Kiesewetter, op. 89/1)",
              "Weisheit", JOptionPane.INFORMATION_MESSAGE);
        
          //Achtung: Vor weiterem zufügen:zuf ist oben auf 0.39 beschränkt

      }
 
    }
    catch (Exception fehler)
    {}     /* Keinen Fehler anzeigen, sondern einfach auf Scherz verzichten */

  }
}
