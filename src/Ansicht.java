/* Ansicht.java */

import java.awt.*;

import javax.swing.*;

import java.awt.event.*;
import java.io.IOException;

/**
 * Klasse Ansicht
 */
/*--------------------------------------------------------------------------*/
public class Ansicht extends JDialog  implements ActionListener, ItemListener {
/*--------------------------------------------------------------------------*/
  private static final long serialVersionUID = 1L;
                                        /** Hauptklasse                     */
  private Miniplaner miniplaner = null;
  private int dialogResult;
                              /** Zeilenende                                */
  private String lineSeparator;
                              /** panel in getContentPane() eingetragen     */
  JPanel panel = null; 
      
  MessenMiniesLabel MiniL;
  JButton bWechseln = null;
                              /** alle in System vorhandene Schriftarten    */
  String[] asfonts = null;
  JComboBox comboBoxSchrift = null;
                              /** Schriftart (immer aktuell)                */
  private  String schriftart = "";
                              /** Schriftgroesse 
                               *  (wird auf Platte als Float gespeichert)   */
  private JTextField editSchrift = null;
  private int schriftgroesse = 0;
                              /** Feldbreite                                */
  private JTextField editBreite = null;
  private int feldbreite = 0;
                              /** Breite - Abstand                          */
  private JTextField editxAbstand = null;
  private int breiteabstand = 0;
                              /** Höhe - Abstand                            */
  private JTextField edityAbstand =null;
  private int hoeheabstand = 0;
                              /** Feldhöhe                                  */
  private JTextField editHoehe = null;
  private int feldhoehe = 0;
                              /** Namensfeldbreite                          */
  private JTextField editName = null;
  private int namensfeldbreite = 0;
                              /** Messenfeldbreite                          */
  private JTextField editMesse = null;
  private int messenfeldbreite = 0;
    
    
  /*========================================================================*/
  public Ansicht(JFrame owner, String title)    {
  /*========================================================================*/
    super(owner, title, true);
    miniplaner = (Miniplaner)owner;
    lineSeparator = System.getProperty("line.separator");
    addWindowListener(new MyClosing(this));
  }
  
  /**
   * Dialog Start
   */
  /*========================================================================*/
  public void startAnsicht() {
  /*========================================================================*/
    initFormAnsicht();
    TextFelderBelegen(true);                         /* 1. Ansicht laden    */

    try    {
      MiniL.setTextAll(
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
        new String[][] {{"X","W"},{"?",""}},
                                        /* ; Color Background[][]           */
        new Color[][] {{Color.WHITE,Color.WHITE},{Color.WHITE,Color.GRAY}});
    }
    catch (Exception fehler)    {
      JOptionPane.showMessageDialog(this,
          "Die automatische Voransicht funktioniert nicht." + lineSeparator +
          fehler.toString(),
          "Fehler",
          JOptionPane.INFORMATION_MESSAGE);
    }
    MiniL.setVisible(true);
    MiniL.showLabel(true);

    }
  
  /**
   * Ansicht Parameter laden
   */
  /*========================================================================*/
  public void TextFelderBelegen(boolean abspeins)    {
  /*========================================================================*/ 
    Integer wert = Integer.valueOf(0);
    try {                                          /* Sicherheits try-catch */
                                       /* Abspeicherung in MiniL übertragen */
      miniplaner.AnsichtLaden(MiniL, abspeins);
                                           /* Edits Beschriften durch MiniL */
      schriftgroesse = MiniL.getSchriftgroesse();
      wert = Integer.valueOf(schriftgroesse);
      editSchrift.setText(wert.toString());
      
      feldbreite = MiniL.getFeldbreite();
      wert = Integer.valueOf(feldbreite);
      editBreite.setText(wert.toString());
      
      hoeheabstand = MiniL.getHoeheabstand();
      wert = Integer.valueOf(hoeheabstand);
      edityAbstand.setText(wert.toString());
      
      breiteabstand = MiniL.getBreiteabstand();
      wert = Integer.valueOf(breiteabstand);
      editxAbstand.setText(wert.toString());
      
      feldhoehe = MiniL.getFeldhoehe();
      wert = Integer.valueOf(feldhoehe);
      editHoehe.setText(wert.toString());
      
      namensfeldbreite = MiniL.getNamensfeldbreite();
      wert = Integer.valueOf(namensfeldbreite);
      editName.setText(wert.toString());
      messenfeldbreite = MiniL.getMessenfeldbreite();
      wert = Integer.valueOf(messenfeldbreite);
      editMesse.setText(wert.toString()); 
      schriftart = MiniL.getSchriftart();
      int i = 0;
      for (i = 0; i < asfonts.length; ++i) {
        if (schriftart.equals(asfonts[i])) 
          break;
      }
                                         /* durch "setSelectedIndex" wird die Steuerung an 
                                          * den Event "comboBoxChanged" gleich weitergeben 
                                          * und der Vorschau aktualisiert: 
                                          * danach läuft hier weiter !!!!!!   */
      if (i < asfonts.length)                        /* Schriftart vorhanden*/
        comboBoxSchrift.setSelectedIndex(i);
      else
        comboBoxSchrift.setSelectedIndex(0);

    }
    catch (Exception fehler){
      JOptionPane.showMessageDialog(this,
          "Die Felder wurden nicht richtig voreingestellt wegen des Fehlers:" + lineSeparator +
          fehler.toString(),
          "Fehler aufgetreten",
          JOptionPane.INFORMATION_MESSAGE);
    }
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


  /**
   * Überprüft, ob alle Angaben Zahlen sind
   */
  /*========================================================================*/
  private boolean allesOK()    {
  /*========================================================================*/
    try    {                                       /* in Zahlen konvertierbar?? */
      schriftgroesse = Integer.valueOf(editSchrift.getText()).intValue();
      feldbreite = Integer.valueOf(editBreite.getText()).intValue();
      breiteabstand = Integer.valueOf(editxAbstand.getText()).intValue();
      feldhoehe = Integer.valueOf(editHoehe.getText()).intValue();
      hoeheabstand = Integer.valueOf(edityAbstand.getText()).intValue();
      namensfeldbreite = Integer.valueOf(editName.getText()).intValue();
      messenfeldbreite = Integer.valueOf(editMesse.getText()).intValue();
                            /* negative Zahlen bitte nie, Null nur manchmal */
      if (schriftgroesse <= 0  ||
          feldbreite <= 0      ||
          breiteabstand < 0    ||
          feldhoehe <= 0       ||
          hoeheabstand < 0     ||
          namensfeldbreite < 0 ||
          messenfeldbreite < 0)
        throw (new NumberFormatException());
    }
    catch (Exception ex) {
      return(false);
    }
    return(true);
  }
    
  /**
   * aktualisiert die Vorschau
   */
  /*========================================================================*/
  public void edit_change(Object obj, ActionEvent e)    {
  /*========================================================================*/
    try  {                       /* absolut unnötiges Sicherheits try-catch */
      if (allesOK())  {
        try  {                                    /* Sicherheits try-catch */
          MiniL.setSizes(schriftart,
                         schriftgroesse,
                         feldbreite,                 /* x = Feldbreite      */
                         feldhoehe,                  /* y = Feldhöhe        */
                         breiteabstand,              /* x = Breite-Abstand  */
                         hoeheabstand,               /* y = Höhe-Abstand    */
                         namensfeldbreite,
                         messenfeldbreite);
          MiniL.showLabel(true);
        }
        catch (Exception fehler)    {
          JOptionPane.showMessageDialog(this,
              "Voransicht konnte nicht oder nicht völlig aktualisiert werden, wegen folgenden Fehlers:" + lineSeparator + 
              fehler.toString(),
              "Fehler",
              JOptionPane.INFORMATION_MESSAGE);
          return;
        }
      }
      else    {
        if (!(editSchrift.getText().equals("")  ||
              editBreite.getText().equals("")   ||
              editHoehe.getText().equals("")    ||
              editxAbstand.getText().equals("") ||
              edityAbstand.getText().equals("") ||
              editName.getText().equals("")     || 
              editMesse.getText().equals("")))
          JOptionPane.showMessageDialog(this,
              "Eine der Eingaben ist keine gültige Zahl.",
              "Falsche Eingabe",
              JOptionPane.INFORMATION_MESSAGE);
      }
    }
    catch (Exception fehler)    {
      JOptionPane.showMessageDialog(this,
          "Hier ein Fehler zu produzieren ist ein Kunststück:" + lineSeparator + 
          "Fehler beim Versuch zu überprüfen, ob eins der Felder leer ist." + lineSeparator +
          fehler.toString(), 
          "Fehler",
          JOptionPane.ERROR_MESSAGE);
      return;
    }
  }
  
  /**
   * Wechselt zw. 1. & 2. Anicht
   */
  /*========================================================================*/
  private void bWechseln_click(Object source, ActionEvent e)    {
  /*========================================================================*/
    try    {
      if (this.getTitle().equals("1. Ansicht"))    {
        this.setTitle("2. Ansicht");
        bWechseln.setText("zur 1. Ansicht");
        TextFelderBelegen(false);                    /* 2. Ansicht laden    */
      }
      else    {
        this.setTitle("1. Ansicht");
        bWechseln.setText("zur 2. Ansicht");
        TextFelderBelegen(true);                     /* 1. Ansicht laden    */
      }
    }
    catch (Exception fehler)    {
      JOptionPane.showMessageDialog(this,
          "Die angezeigten Erte dürften von denen in der Abspeicherung abweichen." + lineSeparator + 
          "Es wird empfohlen dieses Fenster zu schließen." + lineSeparator +
          fehler.toString(),
          "Fehler",
          JOptionPane.INFORMATION_MESSAGE);
    }
  }
    
  /**
   * setzt auf Abspeicherungswert zurück
   */
  /*========================================================================*/
  private void bZuruck_click(Object source, ActionEvent e)    {
  /*========================================================================*/
                                /* kein Sicherheits try-catch, weil trivial */
    if (this.getTitle().startsWith("1"))
      TextFelderBelegen(true);                       /* 1. Ansicht laden    */
    else
      TextFelderBelegen(false);                      /* 2. Ansicht laden    */
    }
  
    /**
     * speichert ab
     */
  /*========================================================================*/
  private void bOk_click(Object source, ActionEvent e)    {
  /*========================================================================*/
    try  {                                         /* Sicherheits try-catch */
      if (allesOK() == false)        {
        JOptionPane.showMessageDialog(this,
            "Eine der Eingaben ist keine gültige Zahl.",
            "Falsche Eingabe",
            JOptionPane.INFORMATION_MESSAGE);
      }
      else  {                                      /* Abspeichern der Daten */
        String datenkette = "";
        MessenMiniesLabel ubergabe;
        for (int x = 1; x <= 2; x++)    {             /* Das angezeigte      */
          if (this.getTitle().startsWith("" + x))    {
            ubergabe = MiniL;
          }
          else  {
                     /* Die Ansicht, die nicht angezeigt wird, 
                      * darf nicht verändert werden,
                      * deshalb wird dafür die alte Abspeicherung verwendet */
            ubergabe = new MessenMiniesLabel(miniplaner, panel);
            boolean eins = true;
            if (x == 2)
              eins = false;
            miniplaner.AnsichtLaden(ubergabe, eins);
          }
                                              /* in der Form :<Name>=<Wert> */
                                                 /* <Ansicht Eigenschaften> */
          datenkette = datenkette + MinieSize.miansa;
          datenkette =  datenkette + lineSeparator;  /* \n                  */
                                                /* <Eigenschaft Schriftart= */ 
          datenkette = datenkette + "  " + MinieSize.miansSchriftart; 
          datenkette = datenkette + MinieSize.midelims +
                       ubergabe.getSchriftart() +
                       MinieSize.midelims +
                       MinieSize.mitokenee + lineSeparator;
                                            /* <Eigenschaft Schriftgroesse= */ 
          datenkette = datenkette + "  " + MinieSize.miansSchriftgroesse; 
          datenkette = datenkette + MinieSize.midelims +
                       Integer.toString(ubergabe.getSchriftgroesse()) +
                       MinieSize.midelims +
                       MinieSize.mitokenee + lineSeparator;
                                                /* <Eigenschaft Feldbreite= */ 
          datenkette = datenkette + "  " + MinieSize.miansFeldbreite; 
          datenkette = datenkette + MinieSize.midelims +
                       Integer.toString(ubergabe.getFeldbreite()) +
                       MinieSize.midelims +
                       MinieSize.mitokenee + lineSeparator;
                                                 /* <Eigenschaft FeldHoehe= */ 
          datenkette = datenkette + "  " + MinieSize.miansFeldHoehe; 
          datenkette = datenkette + MinieSize.midelims +
                       Integer.toString(ubergabe.getFeldhoehe()) +
                       MinieSize.midelims +
                       MinieSize.mitokenee + lineSeparator;
                                                 /* <Eigenschaft x-Abstand= */ 
          datenkette = datenkette + "  " + MinieSize.miansAbstandx; 
          datenkette = datenkette + MinieSize.midelims +
                       Integer.toString(ubergabe.getBreiteabstand()) +
                       MinieSize.midelims +
                       MinieSize.mitokenee + lineSeparator;
                                                 /* <Eigenschaft y-Abstand= */ 
          datenkette = datenkette + "  " + MinieSize.miansAbstandy; 
          datenkette = datenkette + MinieSize.midelims +
                       Integer.toString(ubergabe.getHoeheabstand()) +
                       MinieSize.midelims +
                       MinieSize.mitokenee + lineSeparator;
                                          /* <Eigenschaft Messenfeldbreite= */ 
          datenkette = datenkette + "  " + MinieSize.miansMessenfeldbreite; 
          datenkette = datenkette + MinieSize.midelims +
                       Integer.toString(ubergabe.getMessenfeldbreite()) +
                       MinieSize.midelims +
                       MinieSize.mitokenee + lineSeparator;
                                          /* <Eigenschaft Messenfeldbreite= */ 
          datenkette = datenkette + "  " + MinieSize.miansNamensfeldbreite; 
          datenkette = datenkette + MinieSize.midelims +
                       Integer.toString(ubergabe.getNamensfeldbreite()) +
                       MinieSize.midelims +
                       MinieSize.mitokenee + lineSeparator;
                                                /* </Ansicht Eigenschaften> */
          datenkette = datenkette + MinieSize.mianse + lineSeparator;
        }
                                                     /* Abspeichern         */
        try    {
          Utf8TextFiles.write(miniplaner.mypathstring + miniplaner.save2, datenkette);
        }
        catch (IOException fehler)  {
          JOptionPane.showMessageDialog(this,
              "Fehler beim Speichern der Ansicht, und zwar" + lineSeparator +
              fehler.toString(),
              "Wahrscheinlich nicht wichtig",
               JOptionPane.ERROR_MESSAGE);
          return;
        }
      }
    }
    catch (Exception fehler)        {
      JOptionPane.showMessageDialog(this,
          "Fehler beim Speichern. Versuchen Sie es (nach Änderung einiger Werte) doch noch einmal!" + lineSeparator +
          fehler.toString(),
          "Fehler",
          JOptionPane.ERROR_MESSAGE);
      }
    }
    
    
  /**
   * Die Membervariablen des Objektes "GridBagConstraints"
   * beschreiben die spezifischen Layouteigenschaften des Dialogelements
   */
  /*========================================================================*/
   private GridBagConstraints setGbc(int x,     int y, 
                                     int width, int height)   {
  /*========================================================================*/
     GridBagConstraints gbc = new GridBagConstraints();
     gbc.gridx = x;                       // logische Spalte des linken Rands des Dialogelements
     gbc.gridy = y;                       // logische Zeile des oberen Rands des Dialogelements
     gbc.gridwidth = width;               // horizontale Ausdehnung (in Zellen) des Dialogelements
     gbc.gridheight = height;             // verticale Ausdehnung (in Zellen) des Dialogelements
     gbc.insets = new Insets(2, 2, 2, 2); // Rand setzen
     gbc.anchor = GridBagConstraints.WEST;           /* Kante der Zelle     */
     return gbc;
   }
  /**
   * Dialog Bild zeichnen
   */

  /*========================================================================*/
  private void initFormAnsicht()  {
  /*========================================================================*/
    GridBagConstraints gbc;             /* Objekt für Layouteigenschaften   */
    JPanel panel = new JPanel();
    getContentPane().add(panel);
    Point parloc = miniplaner.getLocation();
    setLocation(parloc.x + 30, parloc.y + 30);
    JPanel panel1 = new JPanel();
                                /* Layout setzen und Komponenten hinzufügen */
    GridBagLayout gbl = null;           /* GridBagLayout für MyLabel        */
    gbl = new GridBagLayout();
    panel1.setLayout(gbl);           /* Layoutmanager "GridBagLayout" setzen */

    Label label1 = new Label();                        /* Label Schriftart: */
    label1.setText("Schriftart:");
    gbc = setGbc(0, 0, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl.setConstraints(label1, gbc);
    panel1.add(label1);
    
    comboBoxSchrift = new JComboBox();               /* ComboBox Schriftart */
                                                       /* Standardschriften */
    GraphicsEnvironment ge =  GraphicsEnvironment.getLocalGraphicsEnvironment();
    asfonts = ge.getAvailableFontFamilyNames();
                                                       /* alle Schriftarten */
    for (int i = 0; i < asfonts.length; ++i) {
      comboBoxSchrift.addItem(new String(asfonts[i]));
    }
    schriftart = asfonts[0];            /* vorgelegung 1. Schriftart */
    comboBoxSchrift.setSelectedIndex(0);
    comboBoxSchrift.addItemListener(this);
    comboBoxSchrift.addActionListener(this);
    gbc = setGbc(0, 1, 1, 1);     /* Layouteigenschaften des Dialogelements */

    gbl.setConstraints(comboBoxSchrift, gbc);
    panel1.add(comboBoxSchrift);
    
    Label label2 = new Label();                      /* Label Schriftgröße: */
    label2.setText("Schriftgröße:");
    gbc = setGbc(1, 0, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl.setConstraints(label2, gbc);
    panel1.add(label2);
    
    editSchrift = new JTextField(4);   /* TextField Schriftgröße */
    editSchrift.setText("");
    MyEditSchrift myEditSchrift = new MyEditSchrift(this);
    editSchrift.addActionListener(myEditSchrift);
    gbc = setGbc(1, 1, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl.setConstraints(editSchrift, gbc);
    panel1.add(editSchrift);

    Label label3 = new Label();                        /* Label Feldbreite: */
    label3.setText("Feldbreite:");
    gbc = setGbc(1, 2, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl.setConstraints(label3, gbc);
    panel1.add(label3);  
    
    editBreite = new JTextField(4);                /* TextField Feldbreite */
    editBreite.setText("");
    MyEditBreite myEditBreite = new MyEditBreite(this);
    editBreite.addActionListener(myEditBreite);
    gbc = setGbc(1, 3, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl.setConstraints(editBreite, gbc);
    panel1.add(editBreite);
    
    Label label31 = new Label();                   /* Label Breite-Abstand: */
    label31.setText("Breite-Abstand:");
    gbc = setGbc(2, 2, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl.setConstraints(label31, gbc);
    panel1.add(label31);  
    
    editxAbstand = new JTextField(4);             /*TextField Breite-Abstand*/
    editxAbstand.setText("");
    MyEditxAbstand myEditxAbstand = new MyEditxAbstand(this);
    editxAbstand.addActionListener(myEditxAbstand);
    gbc = setGbc(2, 3, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl.setConstraints(editxAbstand, gbc);
    panel1.add(editxAbstand);
    
    Label label4 = new Label();                          /* Label Feldhöhe: */
    label4.setText("Feldhöhe:");
    gbc = setGbc(1, 4, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl.setConstraints(label4, gbc);
    panel1.add(label4);
    
    editHoehe = new JTextField(4);                    /* TextField Feldhöhe */
    editHoehe.setText("");
    MyEditHoehe myEditHoehe = new MyEditHoehe(this);
    editHoehe.addActionListener(myEditHoehe);
    gbc = setGbc(1, 5, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl.setConstraints(editHoehe, gbc);
    panel1.add(editHoehe);
    
    Label label41 = new Label();                     /* Label Höhe-Abstand: */
    label41.setText("Höhe-Abstand:");
    gbc = setGbc(2, 4, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl.setConstraints(label41, gbc);
    panel1.add(label41);  
    
    edityAbstand = new JTextField(4);            /* TextField Höhe-Abstand */
    MyEdityAbstand myEdityAbstand = new MyEdityAbstand(this);
    edityAbstand.addActionListener(myEdityAbstand);
    gbc = setGbc(2, 5, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl.setConstraints(edityAbstand, gbc);
    panel1.add(edityAbstand);
    
    Label label5 = new Label();                  /* Label Namensfeldbreite: */
    label5.setText("Namensfeldbreite:");
    gbc = setGbc(1, 6, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl.setConstraints(label5, gbc);
    panel1.add(label5);
    
    editName = new JTextField(4);             /* TextField Namensfeldbreite */
    editName.setText("");
    MyEditName myEditName = new MyEditName(this);
    editName.addActionListener(myEditName);
    gbc = setGbc(1, 7, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl.setConstraints(editName, gbc);
    panel1.add(editName);
    
    Label label6 = new Label();                  /* Label Messenfeldbreite: */
    label6.setText("Messenfeldbreite:");
    gbc = setGbc(2, 6, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl.setConstraints(label6, gbc);
    panel1.add(label6);
    
    editMesse = new JTextField(4);            /* TextField Messenfeldbreite */
    editMesse.setText("");
    MyEditMesse myEditMesse = new MyEditMesse(this);
    editMesse.addActionListener(myEditMesse);
    gbc = setGbc(2, 7, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl.setConstraints(editMesse, gbc);
    panel1.add(editMesse);
    
    JButton bOk = new JButton();                     /* Button Speichern    */
    bOk.setText("Speichern");
    bOk.setToolTipText("aktuelle Einstellungen auf Platte speichern");
    bOk.addActionListener(this);
    gbc = setGbc(3, 2, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl.setConstraints(bOk, gbc);
    panel1.add(bOk);
    
    JButton bZuruck = new JButton();                 /* Button Zurücksetzen */
    bZuruck.setText("Öffnen");
    bZuruck.setToolTipText("Einstellungen von der Platte holen");
    bZuruck.addActionListener(this);
    gbc = setGbc(3, 3, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl.setConstraints(bZuruck, gbc);
    panel1.add(bZuruck);
    
    bWechseln = new JButton();             /* Button zur 2. Ansicht */
    bWechseln.setText("zur 2. Ansicht");
    bWechseln.setToolTipText("Wechsel Ansicht");
    bWechseln.addActionListener(this);
    gbc = setGbc(3, 5, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl.setConstraints(bWechseln, gbc);
    panel1.add(bWechseln);
    
       
    JButton groupBox = new JButton();     /* RadioButton Vorschau */
    groupBox.setText("Vorschau");
    groupBox.setToolTipText("Vorschau mit aktuellen Einstellungen");
    groupBox.addActionListener(this);
    gbc = setGbc(3, 6, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl.setConstraints(groupBox, gbc);
    panel1.add(groupBox);

    JButton bEnde = new JButton();                   /* Button Übernehmen   */
    bEnde.setText("Übernehmen & Schließen");
    bEnde.setToolTipText("Ansicht Einstellungen übernehmen und Fenster schließen");
    bEnde.addActionListener(this);
    gbc = setGbc(2, 10, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl.setConstraints(bEnde, gbc);
    panel1.add(bEnde);  
    
    JButton bAbbr = new JButton();              /* Button Übernehmen   */
    bAbbr.setText("Abbrechen & Schließen");
    bAbbr.setToolTipText("Ansicht Einstellungen verwerfen und Fenster schließen");
    bAbbr.addActionListener(this);
    gbc = setGbc(3, 10, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl.setConstraints(bAbbr, gbc);
    panel1.add(bAbbr);  
     
    JPanel panel2 = new JPanel();
    MiniL = new MessenMiniesLabel(miniplaner, panel2);
    
    panel.setLayout(new BorderLayout());
    panel.add(panel1, BorderLayout.NORTH);
    panel.add(panel2, BorderLayout.CENTER);
  }
  
 /**
   * Ereignisse
   * 
   */
  /*========================================================================*/   
  public void actionPerformed(ActionEvent event) {
  /*========================================================================*/
    String cmd = event.getActionCommand();
    Object source = event.getSource();
    setDialogResult(DialogResult.CANCEL);
//    System.out.println(cmd);
    if (cmd.equals("Speichern"))
      bOk_click(source, event);
    else if (cmd.equals("Öffnen"))
      bZuruck_click(source, event);
    else if (cmd.equals("Übernehmen & Schließen")) {
      setDialogResult(DialogResult.OK);
      setVisible(false);                             /* Fenster unsichtbar  */
      dispose();                             /* Windows Resources freigeben */ 
    }
    else if (cmd.equals("Abbrechen & Schließen")) {
      setDialogResult(DialogResult.CANCEL);
      setVisible(false);                             /* Fenster unsichtbar  */
      dispose();                             /* Windows Resources freigeben */ 
    }
    else if (cmd.equals("zur 2. Ansicht"))
      bWechseln_click(source, event);
    else if (cmd.equals("zur 1. Ansicht"))
      bWechseln_click(source, event);
    else if (cmd.equals("comboBoxChanged"))
      edit_change(source, event);
    else if (cmd.equals("Vorschau")) {
      edit_change(source, event);
    }
  }
   
  /*========================================================================*/  
  public void itemStateChanged(ItemEvent event)   {
  /*========================================================================*/
//    System.out.println("itemStateChanged");
    String sel = (String) event.getItem();
    schriftart = sel;
//    System.out.println("  Combo Auswahl: " + sel);
  
  }
  
   /**
   * Ergebnis true oder false
   */
  /*========================================================================*/
  public boolean getDialogResult()  {
  /*========================================================================*/
    int dr = dialogResult;
    if (dr == DialogResult.OK)
      return (true);
    return (false);
  }
  
  /*
   * Ergebnis nach konstanten setzen
   */  
  /*========================================================================*/
  public void setDialogResult(int dr)  {
  /*========================================================================*/
    dialogResult = dr;
  }
  
    /**
     * EditSchrift Eingabe
     */
  /*--------------------------------------------------------------------------*/
  class MyEditSchrift extends JFrame implements ActionListener  {
  /*--------------------------------------------------------------------------*/
    private static final long serialVersionUID = 1L;
    Ansicht ObjAnsicht;
    /*========================================================================*/
    public MyEditSchrift(JDialog owner)  {
    /*========================================================================*/
     ObjAnsicht =  (Ansicht) owner;
    }
    /*========================================================================*/
    public void actionPerformed(ActionEvent event)    {
    /*========================================================================*/
      Object obj = event.getSource();
      String myEditSchiftField = event.getActionCommand();
      try {
        schriftgroesse = Integer.valueOf(myEditSchiftField).intValue();
//        System.out.println(" MyEditSchrift ActionEvent editField : "  + myEditSchiftField);
        ObjAnsicht.edit_change(obj, event);
      }
      catch (Exception fehler) {
        JOptionPane.showMessageDialog(this,
            "Schriftgröße \"" + myEditSchiftField + "\" ist nicht numerisch" + lineSeparator + 
            "Eingabe wird ignoriert",
            "Fehler",
            JOptionPane.INFORMATION_MESSAGE);  
      }
     }
  }

    /**
     * EditBreite Eingabe
     */
  /*--------------------------------------------------------------------------*/
  class MyEditBreite extends JFrame implements ActionListener   {
  /*--------------------------------------------------------------------------*/
	private static final long serialVersionUID = 1L;
    Ansicht ObjAnsicht;
    /*========================================================================*/
    public MyEditBreite(JDialog owner)    {
    /*========================================================================*/
     ObjAnsicht = (Ansicht) owner;
    }
    /*========================================================================*/
    public void actionPerformed(ActionEvent event)    {
    /*========================================================================*/
      Object obj = event.getSource();
      String myEditBreite = event.getActionCommand();
      try {
        feldbreite = Integer.valueOf(myEditBreite).intValue();
//        System.out.println(" MyEditBreite ActionEvent editField : "  + myEditBreite);
        ObjAnsicht.edit_change(obj, event);
      }
      catch (Exception fehler) {
        JOptionPane.showMessageDialog(this,
            "Feldbreite \"" + myEditBreite + "\" ist nicht numerisch" + lineSeparator + 
            "Eingabe wird ignoriert",
            "Fehler",
            JOptionPane.INFORMATION_MESSAGE);  
      }
    }
  }

  /**
   * EditBreite Eingabe
   */
  /*--------------------------------------------------------------------------*/
  class MyEditHoehe extends JFrame implements ActionListener     {
  /*--------------------------------------------------------------------------*/
	private static final long serialVersionUID = 1L;
    Ansicht ObjAnsicht;
    /*========================================================================*/
    public MyEditHoehe(JDialog owner)    {
    /*========================================================================*/
      ObjAnsicht = (Ansicht) owner;
    }
    /*========================================================================*/
    public void actionPerformed(ActionEvent event)    {
    /*========================================================================*/
      Object obj = event.getSource();
      String myEditHoehe = event.getActionCommand();
      try {
        feldhoehe = Integer.valueOf(myEditHoehe).intValue();
//        System.out.println(" MyEditHoehe ActionEvent editField : "  + myEditHoehe);
        ObjAnsicht.edit_change(obj, event);
      }
      catch (Exception fehler) {
        JOptionPane.showMessageDialog(this,
            "Feldhöhe \"" + myEditHoehe + "\" ist nicht numerisch" + lineSeparator + 
            "Eingabe wird ignoriert",
            "Fehler",
            JOptionPane.INFORMATION_MESSAGE);  
      }
    }
  }

  /**
   * EditName Eingabe
   */
  /*--------------------------------------------------------------------------*/
  class MyEditName extends JFrame implements ActionListener    {
  /*--------------------------------------------------------------------------*/
	private static final long serialVersionUID = 1L;
    Ansicht ObjAnsicht;
    /*========================================================================*/
    public MyEditName(JDialog owner)    {
    /*========================================================================*/
      ObjAnsicht = (Ansicht) owner;
    }
    /*========================================================================*/
    public void actionPerformed(ActionEvent event)    {
    /*========================================================================*/
      Object obj = event.getSource();
      String myEditName = event.getActionCommand();
      try {
        namensfeldbreite = Integer.valueOf(myEditName).intValue();
//        System.out.println(" MyEditName ActionEvent editField : "  + myEditName);
        ObjAnsicht.edit_change(obj, event);
      }
      catch (Exception fehler) {
        JOptionPane.showMessageDialog(this,
            "Feldhöhe \"" + myEditName + "\" ist nicht numerisch" + lineSeparator + 
            "Eingabe wird ignoriert",
            "Fehler",
            JOptionPane.INFORMATION_MESSAGE);  
      }
    }
  }

  /**
   * EditMesse Eingabe
   */
  /*--------------------------------------------------------------------------*/
  class MyEditMesse extends JFrame implements ActionListener    {
  /*--------------------------------------------------------------------------*/
	private static final long serialVersionUID = 1L;
    Ansicht ObjAnsicht;
    /*========================================================================*/
    public MyEditMesse(JDialog owner)    {
    /*========================================================================*/
      ObjAnsicht = (Ansicht) owner;
    }
    /*========================================================================*/
    public void actionPerformed(ActionEvent event)    {
    /*========================================================================*/
      Object obj = event.getSource();
      String myEditMesse = event.getActionCommand();
      try {
        messenfeldbreite = Integer.valueOf(myEditMesse).intValue();
//        System.out.println(" MyEditMesse ActionEvent editField : "  + myEditMesse);
        ObjAnsicht.edit_change(obj, event);
      }
      catch (Exception fehler) {
        JOptionPane.showMessageDialog(this,
            "Messenfeldbreite \"" + myEditMesse + "\" ist nicht numerisch" + lineSeparator + 
            "Eingabe wird ignoriert",
            "Fehler",
            JOptionPane.INFORMATION_MESSAGE);  
      }
    }
  }

  /**
   * EditxAbstand Eingabe
   */
  /*--------------------------------------------------------------------------*/
  class MyEditxAbstand extends JFrame implements ActionListener    {
  /*--------------------------------------------------------------------------*/
	private static final long serialVersionUID = 1L;
    Ansicht ObjAnsicht;
    /*========================================================================*/
    public MyEditxAbstand(JDialog owner)    {
    /*========================================================================*/
      ObjAnsicht = (Ansicht) owner;
    }
    /*========================================================================*/
    public void actionPerformed(ActionEvent event)    {
    /*========================================================================*/
      Object obj = event.getSource();
      String myEditxAbstand = event.getActionCommand();
       try {
        breiteabstand = Integer.valueOf(myEditxAbstand).intValue();
//        System.out.println(" MyEditxAbstand ActionEvent editField : "  + myEditxAbstand);
        ObjAnsicht.edit_change(obj, event);
      }
      catch (Exception fehler) {
        JOptionPane.showMessageDialog(this,
            "Breite-Abstand \"" + myEditxAbstand + "\" ist nicht numerisch" + lineSeparator + 
            "Eingabe wird ignoriert",
            "Fehler",
            JOptionPane.INFORMATION_MESSAGE);  
      }
     }
  }

  /**
   * EdityAbstand Eingabe
   */
  /*--------------------------------------------------------------------------*/
  class MyEdityAbstand extends JFrame implements ActionListener    {
  /*--------------------------------------------------------------------------*/
	private static final long serialVersionUID = 1L;
    Ansicht ObjAnsicht;
    /*========================================================================*/
    public MyEdityAbstand(JDialog owner)    {
    /*========================================================================*/
      ObjAnsicht = (Ansicht) owner;
    }
    /*========================================================================*/
    public void actionPerformed(ActionEvent event)    {
    /*========================================================================*/
      Object obj = event.getSource();
       String myEdityAbstand = event.getActionCommand();
       try {
        hoeheabstand = Integer.valueOf(myEdityAbstand).intValue();
//        System.out.println(" MyEdityAbstand ActionEvent editField : "  + myEdityAbstand);
        ObjAnsicht.edit_change(obj, event);
      }
      catch (Exception fehler) {
        JOptionPane.showMessageDialog(this,
            "Höhe-Abstand \"" + myEdityAbstand + "\" ist nicht numerisch" + lineSeparator + 
            "Eingabe wird ignoriert",
            "Fehler",
            JOptionPane.INFORMATION_MESSAGE);  
      }
     }
  }
  
  /**
   * Fenster schließen und 
   */
  /*--------------------------------------------------------------------------*/
  public class MyClosing extends WindowAdapter {
  /*--------------------------------------------------------------------------*/
    Ansicht ObjAnsicht;
 
    /*========================================================================*/
    public MyClosing(JDialog owner)    {
    /*========================================================================*/
      ObjAnsicht = (Ansicht) owner;
    }
    
     /**
     * @return <code>true<code/> nur bei "Übernemen".
     */
    /*========================================================================*/ 
    public void windowClosing(WindowEvent event)  {
    /*========================================================================*/
      boolean ret = getDialogResult();
      if ((ret == true)   &&
          (allesOK() == true))
         setDialogResult(DialogResult.OK);
      else
         setDialogResult(DialogResult.NONE);
      return;
    } 
  }
}
