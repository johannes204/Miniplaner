/* Kalender.java */

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableColumnModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableModel;
import java.io.IOException;

/**
   
 */

/*--------------------------------------------------------------------------*/
public class MessenKalender extends JDialog implements ActionListener,
                                                       ItemListener,
                                                       MouseListener,
                                                       FocusListener {
/*--------------------------------------------------------------------------*/
  private static final long serialVersionUID = 1L;
                              /** angezeigter Monat                         */
  private MesseKalender monat;
  private MessZeit messen[] = new MessZeit[MinieSize.NUMBER_MESSEN];
                              /** folgende werden nur 
                               * für die Ubergabe gebraucht                 */
  public MesseKalender t_messen[] = new MesseKalender[MinieSize.NUMBER_MESSEN];
  public Point p_Viele[] = new Point[t_messen.length];
  public String p_Kommentar[] = new String[t_messen.length];
                              /** Hauptklasse                               */
  private Miniplaner miniplaner = null;
                              /** Label-Object um Ansicht-Parameter zu holen*/
  private MessenMiniesLabel labelParameter = null;
                              /** Return-Wert als int Wert                  */
  private int dialogResult;
                              /** Zeilenende                                */
  private String lineSeparator;
  private JTable tableKalender = null;
  private String [] wochentag = new String[] {"Montag", 
		                                      "Dienstag", 
		                                      "Mittwoch", 
		                                      "Donnerstag", 
		                                      "Freitag", 
		                                      "Samstag", 
		                                      "Sonntag"};

                                        /* Oberfläche Objekte               */
  private JPanel panel;                 /* Hauptpanel                       */
  private JPanel panel1;                /* Panel für Monat                  */
  private JPanel panel2;                /* Panel für Wochentage             */
                                        /* Panel für check, eZeit, eViele   */
  private JPanel panelcheck[] = new JPanel[MinieSize.NUMBER_DAY_MESSEN];
  private JPanel panel3;                /* Panel für Standardmesse          */
  private JButton bOK = new JButton();
  private JButton bAbbr = new JButton();
  private JLabel lMonat = new JLabel();
  private JButton bKleiner = new JButton();
  private JButton bGroesser = new JButton();
  private JButton bStandard = new JButton();
                              /** Eingabemöglichkeiten für Uhrzeit Messen 
                               *  und Ministranten  (für  Weihrauch)        */
  private JCheckBox check[] = new JCheckBox[MinieSize.NUMBER_DAY_MESSEN];
                              /** Uhrzeit der Messen                        */
  private JTextField eZeit[] = new JTextField[MinieSize.NUMBER_DAY_MESSEN];
                               /** Anzahl Ministranten und 
                                * Ministranten für Weihrauch                */
  private JTextField eViele[] = new JTextField[MinieSize.NUMBER_DAY_MESSEN];
                              /** Zusatzkommentare zu Gottesdiensten       */
  private JTextField eKommentar[] = new JTextField[MinieSize.NUMBER_DAY_MESSEN];
                              /** Monatskalender  (42 Zellen) max 37 belegt */
  private CellTag ltage [] = new CellTag[42];
                              /** Anzahl Zeilen für Tagesdatum im Monat     */
  private int NUMBER_DAY_ROWS = 6;
                              /** Löschen Messe vom Anwender frei           */
  boolean deselect =  false;
                              /** Objekt für Layouteigenschaften            */
  private GridBagConstraints gbc3;
  private GridBagLayout gbl3 = null;

  /*========================================================================*/
  public MessenKalender(JFrame owner, String title) {
  /*========================================================================*/
    super(owner, title, true);
    miniplaner = (Miniplaner)owner;
    lineSeparator = System.getProperty("line.separator");
  }

  private String normalisiereZeit(String eingabe) {
    String text = eingabe.trim();
    if (text.length() == 0)
      return "";

    int stunde;
    int minute;
    try {
      if (text.indexOf(":") >= 0) {
        String[] teile = text.split(":", -1);
        if (teile.length != 2 || teile[0].length() == 0 || teile[1].length() == 0)
          throw new NumberFormatException();
        stunde = Integer.parseInt(teile[0]);
        minute = Integer.parseInt(teile[1]);
        if (teile[1].length() == 1)
          minute *= 10;
      }
      else if (text.length() <= 2) {
        stunde = Integer.parseInt(text);
        minute = 0;
      }
      else if (text.length() <= 4) {
        stunde = Integer.parseInt(text.substring(0, text.length() - 2));
        minute = Integer.parseInt(text.substring(text.length() - 2));
      }
      else {
        throw new NumberFormatException();
      }
    }
    catch (NumberFormatException fehler) {
      throw new NumberFormatException();
    }

    if (stunde < 0 || stunde > 23 || minute < 0 || minute > 59)
      throw new NumberFormatException();
    return String.format("%02d:%02d", stunde, minute);
  }

  private int getSelectedDayIndex() {
    for (int x = 0; x < 37; x++)
      if (ltage[x].backgroundColor == Color.WHITE)
        return x;
    return -1;
  }

  private void beginNewAppointment() {
    if (getSelectedDayIndex() < 0)
      return;
    for (int x = 0; x < check.length; x++) {
      if (!check[x].isSelected()) {
        check[x].setSelected(true);
        eZeit[x].requestFocusInWindow();
        eZeit[x].selectAll();
        return;
      }
    }
    JOptionPane.showMessageDialog(this,
        "Für diesen Tag sind bereits alle möglichen Termine belegt.",
        "Keine freie Messezeit",
        JOptionPane.INFORMATION_MESSAGE);
  }

  private void focusDayCell(int dayIndex) {
    if (tableKalender == null || dayIndex < 0)
      return;
    tableKalender.changeSelection(dayIndex / wochentag.length,
        dayIndex % wochentag.length, false, false);
    tableKalender.requestFocusInWindow();
  }

  private void confirmInput() {
    int dayIndex = getSelectedDayIndex();
    if (dayIndex >= 0 && ltage_LostFocus())
      focusDayCell(dayIndex);
  }

  private void beginAppointmentAtFocusedDay() {
    if (tableKalender == null)
      return;
    int row = tableKalender.getSelectedRow();
    int column = tableKalender.getSelectedColumn();
    int dayIndex = row * wochentag.length + column;
    if (row < 0 || column < 0 || dayIndex >= ltage.length ||
        ltage[dayIndex].tag.equals(""))
      return;
    if (getSelectedDayIndex() != dayIndex)
      ltage_Click(ltage[dayIndex]);
    beginNewAppointment();
  }

  /*========================================================================*/
  public void startKalender(MesseKalender u_messen[], Point u_Viele[], String u_Kommentar[]) {
  /*========================================================================*/

    setBackground(Color.lightGray);
    setLayout(new BorderLayout());
    Point parloc = miniplaner.getLocation();
    setLocation(parloc.x + 30, parloc.y + 30);
    MesseKalender jetzt = new MesseKalender();       /* aktuelles Datum     */
    labelParameter = miniplaner.getLabelParameter();
    
    try  {         /*Sicherheits try-catch erspart try-catches in den inits */
      initFormKalender();   
      initLabelsKalender();
      initEdits();
      
      panel.add(panel1,BorderLayout.NORTH);
      panel.add(panel2,BorderLayout.CENTER);
      for (int x = 0; x < panelcheck.length; x++) {
        panel3.add(panelcheck[x]);
    	gbc3 = setGbc(1, x, 1, 1);     /* Layouteigenschaften des Dialogelements */
        gbc3.insets.left = 25;
        gbl3.setConstraints(panelcheck[x], gbc3);
      }
      panel.add(panel3,BorderLayout.SOUTH);
    }
    catch (Exception fehler) {
      JOptionPane.showMessageDialog(this,
              "Nicht in der Lage diese Fenster anzuzeigen, wegen: " + lineSeparator + 
              fehler.toString(), 
              "Fehler", 
              JOptionPane.ERROR_MESSAGE);
      setDialogResult(DialogResult.CANCEL);
      setVisible(false);
      dispose();
    }
    
    boolean test = false;
    if (test)
      return;
    
    monat = new MesseKalender(jetzt.getYear(), jetzt.getMonth(), 1).addMonths(1);
    for (int x = 0; x < messen.length; x++) {
      messen[x] = new MessZeit();
      messen[x].Tag = new MesseKalender(0);
      messen[x].Zeit[0] = "";
      messen[x].Zeit[1] = "";
      messen[x].Zeit[2] = "";
      messen[x].Zeit[3] = "";
      messen[x].Zeit[4] = "";
      messen[x].Zeit[5] = "";
      for (int y = 0; y < messen[x].Kommentar.length; y++)
        messen[x].Kommentar[y] = "";
    }
    try {                                          /* Sicherheits try-catch */
                            /* messen füllen mit uU schon vorhandenen Daten */
      for (int x = 0, y = 0; x < messen.length; x++) {
        if (u_messen[x].equals(new MesseKalender(0)))
          break;
        if ((x != 0) &&
            (u_messen[x].getDate().equals(u_messen[x-1].getDate())))
          y--;
      
        messen[y].Tag = new MesseKalender(u_messen[x].getYear(), u_messen[x].getMonth(), 
                                          u_messen[x].getDay());
        for (int z = 0; z < messen[y].Zeit.length;z++)  {
          if (messen[y].Zeit[z].equals(""))  {
            if (u_messen[x].getMinute() >= 10)
              messen[y].Zeit[z] = u_messen[x].getHour() + ":" + u_messen[x].getMinute();
            else
              messen[y].Zeit[z] = u_messen[x].getHour() + ":0" + u_messen[x].getMinute();
            messen[y].Xviele[z] = u_Viele[x].x;
            messen[y].Wviele[z] = u_Viele[x].y;
            messen[y].Kommentar[z] = u_Kommentar[x];
            y++;
            break;
          }
        }
      }
    }
    catch (Exception fehler)  {
       JOptionPane.showMessageDialog(this,
              "Bisher bereits eingegebene Termine konnten aufgrund folgenden Fehlers" + lineSeparator + 
              "nicht übernommen werden:" + lineSeparator + 
              fehler.toString(), 
              "Fehler", 
              JOptionPane.ERROR_MESSAGE);
                   /* Messen wieder auf leer stellen, damit nichts passiert */
      for (int x = 0; x < messen.length; x++) {
        messen[x] = new MessZeit();
        messen[x].Tag = new MesseKalender(0);
        messen[x].Zeit[0] = "";
        messen[x].Zeit[1] = "";
        messen[x].Zeit[2] = "";
        messen[x].Zeit[3] = "";
        messen[x].Zeit[4] = "";
        messen[x].Zeit[5] = "";
        for (int y = 0; y < messen[x].Kommentar.length; y++)
          messen[x].Kommentar[y] = "";
      }
    }
    
    addWindowListener(new WindowAdapter() {
      public void windowOpened(WindowEvent event) {
        int ersterTagIndex = (monat.getDayOfWeek() + 6) % wochentag.length;
        focusDayCell(ersterTagIndex);
        ltage_Click(ltage[ersterTagIndex]);
      }
    });
    LabelsBeschriften();
  }

  /**
   * Kalender überlädt dispose, damit es die Komponentenliste
   * bereinigen kann.
   */
  /*========================================================================*/
  private void endWindows()    {
  /*========================================================================*/
    setVisible(false);                               /* Fenster unsichtbar  */
    dispose();                               /* Windows Resources freigeben */ 
  }
  
  /**
   * richtigen Monat anzeigen & in richtigen Farben
   */
  /*========================================================================*/
  private void LabelsBeschriften()  {
  /*========================================================================*/
    MesseKalender monatsEnde;
    int et = 0;
    
    try {                                   /* Ausgabe des aktuellen Monats */
      switch (monat.getMonth()) {
        case 1:
          lMonat.setText("Januar " + monat.getYear());
          break;
        case 2:
          lMonat.setText("Februar " + monat.getYear());
          break;
        case 3:
          lMonat.setText("März " + monat.getYear());
          break;
        case 4:
          lMonat.setText("April " + monat.getYear());
          break;
        case 5:
          lMonat.setText("Mai " + monat.getYear());
          break;
        case 6:
          lMonat.setText("Juni " + monat.getYear());
          break;
        case 7:
          lMonat.setText("Juli " + monat.getYear());
          break;
        case 8:
          lMonat.setText("August " + monat.getYear());
          break;
        case 9:
          lMonat.setText("September " + monat.getYear());
          break;
        case 10:
          lMonat.setText("Oktober " + monat.getYear());
          break;
        case 11:
          lMonat.setText("November " + monat.getYear());
          break;
        case 12:
          lMonat.setText("Dezember " + monat.getYear());
          break;
      }
                                                     /* Monat Jahr          */
      miniplaner.setMonatText(lMonat.getText());
                                               /* Letzter Tag dieses Monats */
      monatsEnde = monat.addMonths(1);
      monatsEnde = monatsEnde.addDays(-1);
                                                     /* Leerung der Felder  */
      for (int i = 0; i < ltage.length; i++) {
    	ltage[i].tag = new String ("");
    	ltage[i].tagStdMesse = false;                /* keine Messe am Tag  */
	    ltage[i].backgroundColor = SystemColor.text; 
	    ltage[i].foregroundColor = Color.BLACK;
      }
                                                 /* Beschriftung der Labels */
      et = monat.getDayOfWeek();
      if (et == 0)
        et = 7;
      for (int x = 1; x <= monatsEnde.getDay(); x++) {
        ltage[et - 2 + x].tag = new String("" + x);
      }
                                 /* Die die bereits Daten haben rot anmalen */
      for (int x = 0; x < messen.length ; x++) {
        if (messen[x].Tag.equals(new MesseKalender(0)))
          break;
        if (((messen[x].Tag.getMonth() == monat.getMonth()) &&
             (messen[x].Tag.getYear() == monat.getYear()))){
          ltage[et - 2 + messen[x].Tag.getDay()].foregroundColor = Color.RED;
          ltage[et - 2 + messen[x].Tag.getDay()].tagStdMesse = true;
        }
      }
                                                    /* Den ersten anklicken */
//      ltage_Click(ltage[et - 1]); 
    }
    catch (Exception fehler)  {
      JOptionPane.showMessageDialog(this,
          "Die Felder konnten nicht richtig beschriftet werden. " + lineSeparator + 
          "Fortfahren mit dem Fenster ist besonders dann riskant, wenn nicht einmal der Kalender richtig ist." + lineSeparator  +
          "Es wird empfohlen dieses Fenster mit Abbrechen zu schließen. Fehler:" + lineSeparator +
          fehler.toString(), 
          "Fehler", 
          JOptionPane.ERROR_MESSAGE);
      return;
    }
    if (tableKalender == null)
      showTableKaleder(panel2);
    else {
      tableKalender.clearSelection();
      refreshCalendarTable();
    }
  }

  /**
   * Monat ändern
   */
  /*========================================================================*/
  private void bKleiner_click(Object source, ActionEvent e)  {
  /*========================================================================*/
    try {                                          /* Sicherheits try-catch */
      boolean weiter = ltage_LostFocus();
      if (weiter == false)
        return;
                                         /* Checkboxen und edits reinigen */
      for (int x = 0; x < check.length; x++) {
    	check[x].setSelected(false);
    	eZeit[x].setText("");
    	eViele[x].setText("");
    	eKommentar[x].setText("");
      }

      monat = monat.addMonths(-1);
      LabelsBeschriften();
    }
    catch (Exception fehler) {
        JOptionPane.showMessageDialog(this,
            "Fehler beim Verändern des Monats."+ lineSeparator + 
            fehler.toString(),
            "Fehler",
            JOptionPane.INFORMATION_MESSAGE);
      MesseKalender jetzt = new MesseKalender();
      monat = new MesseKalender(jetzt.getYear(), jetzt.getMonth(), 1).addMonths(1);
      LabelsBeschriften();
    }
  }
  /**
   * Monat ändern
   */
  /*========================================================================*/
  private void bGroesser_click(Object source, ActionEvent e)  {
  /*========================================================================*/
    try {                                          /* Sicherheits try-catch */
      boolean weiter = ltage_LostFocus();
      if (weiter == false)
        return;
                                        /* Checkboxen und edits reinigen */
      for (int x = 0; x < check.length; x++) {
    	check[x].setSelected(false);
    	eZeit[x].setText("");
    	eViele[x].setText("");
    	eKommentar[x].setText("");
      }
      
      monat = monat.addMonths(1);
      LabelsBeschriften();
    }
    catch (Exception fehler)  {
       JOptionPane.showMessageDialog(this,
             "Fehler beim Verändern des Monats."+ lineSeparator + 
           fehler.toString(),
           "Fehler",
           JOptionPane.INFORMATION_MESSAGE);
      MesseKalender jetzt = new MesseKalender();
      monat = new MesseKalender(jetzt.getYear(), jetzt.getMonth(), 1).addMonths(1);
      LabelsBeschriften();
    }
  }
  
  /**
   * Lost_Focus aufrufen &
   * Felder neu beschriften/ einfärben
   */
  /*========================================================================*/
  private void ltage_Click(Object source)  {
  /*========================================================================*/
    int nr = 0;
    int tg;
    
    try {                                          /* Sicherheits try-catch */
      for (int x = 0; x < 37; x++)               /* geklicktes Label suchen */
        if (source.equals(ltage[x])) {
          nr = x;                                   /* Index vom Tag-Auswahl*/
          break;
        }
      if (ltage[nr].tag.equals(""))                  /* kein KalenderTag    */
        return;
      
                                         /* Die letzten Eingaben übernehmen */
      boolean weiter = ltage_LostFocus();
      if (weiter == false)
        return;

 //     System.out.println("ltage_Click() Tag: ("  + Integer.valueOf(ltage[nr].tag) + ")");
                                                    /* fürben dieses Labels */
      ltage[nr].backgroundColor = Color.WHITE;
    
                                           /* Checkboxen und edits reinigen */
      for (int x = 0; x < check.length; x++)
        check[x].setSelected(false);
    
                            /* bisherige Einstellungen dazu sichtbar machen */
      Integer p1 = Integer.valueOf(ltage[nr].tag);
      tg = p1.intValue();
      for (int x = 0; x < messen.length ; x++)  {
                                                       /* Tag gab's bereits */
        if (messen[x].Tag.equals(new MesseKalender(monat.getYear(), monat.getMonth(), tg))) {
          for (int y = 0; y < check.length; y++) {
            if (!messen[x].Zeit[y].equals("")) {
              check[y].setSelected(true);
              eViele[y].setText("" + messen[x].Xviele[y] + " " + messen[x].Wviele[y]);
              eZeit[y].setText(messen[x].Zeit[y]);
              eKommentar[y].setText(messen[x].Kommentar[y]);
            }
          }
          break;
        }
                                        /* es gibt keine Daten über den Tag */
        else if (messen[x].Tag.equals(new MesseKalender(0)))
          break;
      }
    }
    catch (Exception fehler) {
      JOptionPane.showMessageDialog(this,
          "Die Daten, die bereits über diesen Tag existieren konnten nicht angezeigt werden." + lineSeparator +
          fehler.toString(), 
          "Fehler",
          JOptionPane.INFORMATION_MESSAGE);
    }
    
  }
  
  /**
   * Die Eingaben des verlassenen Labels übernehmen
   */
  /*========================================================================*/
  private boolean ltage_LostFocus()  {
  /*========================================================================*/
    int nr = 0;
    int tg;
                                                /*verlassenes Label suchen */
    for (int x = 0; x < 37; x++) {
      if (ltage[x].backgroundColor == Color.WHITE) {
        nr = x;
        break;
      }
      if ( x == 36)
        return true;
    }
    ltage[nr].backgroundColor = SystemColor.text;
//    System.out.println("ltage_LostFocus() Tag: ("  + Integer.valueOf(ltage[nr].tag) + ")");   
    try {                                          /* Sicherheits try-catch */
      Integer p1 = Integer.valueOf(ltage[nr].tag); 
      tg = p1.intValue();
      for (int x = 0; x < messen.length ; x++)  {
        if (messen[x].Tag.equals(new MesseKalender(monat.getYear(), monat.getMonth(),tg)))  {
                                               /* Messen eines Tages ändern */
                                                      /* Diesen Tag löschen */
          if (!(check[0].isSelected() ||
                check[1].isSelected() ||
                check[2].isSelected() ||
               (check[3].isSelected() && !(eZeit[3].getText().equals(""))) ||
               (check[4].isSelected() && !(eZeit[4].getText().equals(""))) ||
               (check[5].isSelected() && !(eZeit[5].getText().equals(""))) )) {
            int y = x;
            for (; y < messen.length ; y++) {
              if (messen[y].Tag.equals(new MesseKalender(0)))
                break;
            }
            messen[x].Tag = messen[y - 1].Tag;
            messen[y -1].Tag = new MesseKalender(0);
            for (int z = 0; z < messen[0].Zeit.length; z++) {
              messen[x].Zeit[z] = messen[y - 1].Zeit[z];
              messen[y -1].Zeit[z] = "";
              messen[x].Xviele[z] = messen[y - 1].Xviele[z];
              messen[y -1].Xviele[z] = 0;
              messen[x].Wviele[z] = messen[y - 1].Wviele[z];
              messen[y -1].Wviele[z] = 0;
              messen[x].Kommentar[z] = messen[y - 1].Kommentar[z];
              messen[y -1].Kommentar[z] = "";
            }
          
//            ltage[nr].setForeColor(Color.WINDOWTEXT);
            ltage[nr].foregroundColor = Color.BLACK;
            ltage[nr].tagStdMesse = false;
          }
                                            /* es gibt den Tag bereits und
                                             *  es soll ihn weiterhin geben,
                                             * uU mit anderen Werten        */
          else  {
                                     /* Prüfen ob die Eingaben korrekt sind */
            int i_Viele[][] = eingabePrufen();
            if (i_Viele.length == 1)  {
//              ltage_Click(ltage[nr]);
              return false;
            }
                                                  /* übernahme der Eingaben */
            for (int y = 0; y < check.length; y++) {
              if (check[y].isSelected() && !(eZeit[y].getText().equals("")))  {
                messen[x].Zeit[y] = eZeit[y].getText();
                messen[x].Xviele[y] = i_Viele[0][y];
                messen[x].Wviele[y] = i_Viele[1][y];
                messen[x].Kommentar[y] = eKommentar[y].getText();
              }
              else {
                messen[x].Zeit[y] = "";
                messen[x].Xviele[y] = 0;
                messen[x].Wviele[y] = 0;
                messen[x].Kommentar[y] = "";
              }
            }
            ltage[nr].foregroundColor = Color.RED;
            ltage[nr].tagStdMesse = true;
          }
          break;
        }
        else if (messen[x].Tag.equals(new MesseKalender(0))                   &&
                (check[0].isSelected()                                      ||
                 check[1].isSelected()                                      ||
                 check[2].isSelected()                                      ||
                (check[3].isSelected() && !(eZeit[3].getText().equals(""))) ||
                (check[4].isSelected() && !(eZeit[4].getText().equals(""))) ||
                (check[5].isSelected() && !(eZeit[5].getText().equals(""))) )) {
                                                     /* Neue Messzeit       */
                                     /* Prüfen ob die Eingaben korrekt sind */
          int i_Viele[][] = eingabePrufen();
          if (i_Viele.length == 1)  {
//            ltage_Click(ltage[nr]);
            return false;
          }
        
          messen[x].Tag = new MesseKalender(monat.getYear(), monat.getMonth(),tg);
          for (int y = 0; y < check.length; y++)
            if (check[y].isSelected() && !(eZeit[y].getText().equals("")))  {
              messen[x].Zeit[y] = eZeit[y].getText();
              messen[x].Xviele[y] = i_Viele[0][y];
              messen[x].Wviele[y] = i_Viele[1][y];
              messen[x].Kommentar[y] = eKommentar[y].getText();
            }
        
          ltage[nr].foregroundColor = Color.RED;
          ltage[nr].tagStdMesse = true;
          break;
        }
                                          /* Es gab den Tag vorher nicht und
                                           *  es wurde nichts gemacht       */
        else if (messen[x].Tag.equals(new MesseKalender(0)) &&
                      !(check[0].isSelected() ||
                        check[1].isSelected() ||
                        check[2].isSelected() ||
                       (check[3].isSelected() && !(eZeit[3].getText().equals(""))) ||
                       (check[4].isSelected() && !(eZeit[4].getText().equals(""))) ||
                       (check[5].isSelected() && !(eZeit[5].getText().equals(""))) ))
          break;
                                        /* Es gibt bereits 40 Messtage:voll */
        else if (x == messen.length - 1)
          JOptionPane.showMessageDialog(this,
              "Noch mehr Tage gehen nicht in meinen Kopf! Und selbst jetzt sind's wohl schon zu viele!" + lineSeparator + 
              "Es wird schwer empfohlen den Miniplan abzuspecken.", 
              "Überlastung des Programms",
              JOptionPane.INFORMATION_MESSAGE);
      }
      refreshCalendarTable();
      return true;
    }
    catch (Exception fehler)   {
      JOptionPane.showMessageDialog(this,
              "Die Änderungen konnten nicht oder vielleicht nur teilweise übernommen werden."  + lineSeparator + 
              "Prüfen Sie das bitte nach und seien Sie auf weitere Programmfehler gefasst."  + lineSeparator +
              fehler.toString(), 
              "Fehler", 
              JOptionPane.ERROR_MESSAGE);
      return(false);
    }
  }
  /**
   * Hilfssub für ltage_LostFocus
   * Prüft Eingaben auf Richtigkeit
   * (eingabePrufen[0] enthält Xviele; eingabePrufen[1] enthält Wviele)
   */
  /*========================================================================*/
  private int[][] eingabePrufen()  {
  /*========================================================================*/
    int i_Xviele[] = new int[messen[0].Xviele.length];
    int i_Wviele[] = new int[messen[0].Wviele.length];
    
    boolean messeZeit = false;
    for (int x = 0; x < check.length; x++) {
      if (!eZeit[x].getText().equals(""))
        messeZeit = true;
     }
    if (messeZeit == false) {                   /* keine Messe Zeit Eintrag */
      JOptionPane.showMessageDialog(this,
          "Keine Zeitangabe für die Messe",
          "Falsche Eingabe",
          JOptionPane.INFORMATION_MESSAGE);
      return new int[1][1];
    }
    
    try {                                          /* Sicherheits try-catch */
                        /* überprüfen, ob angeg. Uhrzeiten auch Zeiten sind */
                        /* ähnliche Routinen in StandardMessen.eingabePrufen
                         * und MinisBearbeiten.eingabePrufen                */
      for (int y = 0; y < MinieSize.NUMBER_DAY_MESSEN; y++)  {
        try    {
          if (!eZeit[y].getText().equals(""))  {
                                         /* Ist die Zeitangabe richtig lang
                                          * und hat sie einen Doppelpunkt?  */
            String test = normalisiereZeit(eZeit[y].getText());
            eZeit[y].setText(test);
            int dopp = test.indexOf(":");
            if ( (dopp != 1 && dopp != 2) || (test.substring(dopp + 1).length() != 2))  {
              NumberFormatException fehler = new NumberFormatException();
              throw fehler;
            }
                                           /* kommen auch bloß Ziffern vor? */
            int test2 = Integer.valueOf(test.replace(':','1')).intValue();
            if (test2 <= 0) {
              NumberFormatException fehler = new NumberFormatException();
              throw fehler;
            }
            int h1 = Integer.valueOf(test.substring(0, dopp)).intValue();
            int s1 = Integer.valueOf(test.substring(dopp + 1)).intValue();
            if ((h1 > 23)  ||
                (s1 > 59)) {
              NumberFormatException fehler = new NumberFormatException();
              throw fehler;	
            } 
                       /* Dann müsste ja eine Formatierung in Zeit klappen? */
                       /* Fehlerursche hier zB zu große Zahlen              */
            MesseKalender t_test = new MesseKalender(2000,1,1,
            Integer.valueOf(test.substring(0,dopp)).intValue(),
            Integer.valueOf(test.substring(dopp +1)).intValue());
          }
        }
        catch (NumberFormatException nffehler)  {
          JOptionPane.showMessageDialog(this,
              "Die Angabe " + eZeit[y].getText() + " ist keine gültige Zeitangabe. Erlaubt sind z. B. 9, 930, 9:5 (9:50) oder 09:30.",
              "Falsche Eingabe",
              JOptionPane.INFORMATION_MESSAGE);
          eZeit[y].setText("");
          return new int[1][1];
        }
      } 
                                   /* überprüfen der angegebenen Minizahl und 
                                    * Schreiben in i_Xviele und i_Wviele    */
      for (int y = 0; y < check.length; y++)  {
        if (check[y].isSelected() && !(eZeit[y].getText().equals("")))  {
          try  {
                                           /* Es kommt kein Leerzeichen vor */
            if (eViele[y].getText().trim().indexOf(" ") == -1)  {
              if (eViele[y].getText().trim().equals(""))
                i_Xviele[y] = 0;
              else
                i_Xviele[y] = Integer.valueOf(eViele[y].getText().trim()).intValue();
              i_Wviele[y] = 0;
            }
                                            /* Es kommt ein Leerzeichen vor */
            else  {
              i_Xviele[y] = Integer.valueOf(eViele[y].getText().trim().substring(0, 
            		                        eViele[y].getText().trim().indexOf(" "))).intValue();
              i_Wviele[y] = Integer.valueOf(eViele[y].getText().trim().substring(eViele[y].getText().trim().lastIndexOf(" ") + 1)).intValue();
            }
          }
          catch ( NumberFormatException nffehler )          {
            JOptionPane.showMessageDialog(this,
                "Die Angabe " + eViele[y].getText() + " ist keine gültige Ministrantenzahlangabe in der Form xx ww", 
                "Falsche Eingabe",
                JOptionPane.INFORMATION_MESSAGE);
            eViele[y].setText("");
            return new int[1][1];
          }
        }
      }
      int uber[][] = new int[2][i_Xviele.length];
      uber[0] = i_Xviele;
      uber[1] = i_Wviele;
      return uber;
    }
    catch (Exception fehler) {
      JOptionPane.showMessageDialog(this,
          "Fehler beim Versuch die gemachten Eingaben (Uhrzeit und Ministrantenzahl) zu interpretieren."+ lineSeparator +
          fehler.toString(),
          "Fehler",
          JOptionPane.INFORMATION_MESSAGE);
      return new int[1][1];
    }
  }
  
  /**
   * Textfelder sollen nur bei linkem Haken beschreibbar sein
   */
  /*========================================================================*/
  private void check_checkedChanged(Object source, ItemEvent e)  {
  /*========================================================================*/
	boolean setblack = false;
    try {                                          /* Sicherheits try-catch */
                                              /* Suche nach richtigem check */
      for (int x = 0; x < check.length; x++)  {
        if (source.equals(check[x]))  {
                                  /* Wurde Haken reingekreuzt oder gelöscht */
          if (check[x].isSelected()) {
            eZeit[x].setEnabled(true);
            eViele[x].setEnabled(true);
            boolean andererTerminAusgewaehlt = false;
            for (int y = 0; y < check.length; y++) {
              if (y != x && check[y].isSelected()) {
                andererTerminAusgewaehlt = true;
                break;
              }
            }
            if (!andererTerminAusgewaehlt && eViele[x].getText().trim().equals(""))
              eViele[x].setText("2 0");
            eKommentar[x].setEnabled(true);
            deselect = true;
          }
          else  {
            eZeit[x].setEnabled(false);
            eZeit[x].setText("");
            eViele[x].setEnabled(false);
            eViele[x].setText("");
            eKommentar[x].setEnabled(false);
            eKommentar[x].setText("");
            if (deselect)
              setblack = true;                       /* evtl. keine Messe mehr*/ 
          }
          break;
        }
      }
    }
    catch (Exception fehler)    {
      JOptionPane.showMessageDialog(this,
          "Fehler beim Versuch, die Beschreibbarkeit der Datums- und Ministrantenanzahlfelder an den Haken zu binden. " + lineSeparator + 
          "Sorgen Sie bitte selbst dafür nur in Felder zu schreiben, vor denen der Haken gesetzt ist." + lineSeparator +
          fehler.toString(),
          "Fehler",
          JOptionPane.INFORMATION_MESSAGE);
      return;
    }
    
    try {                                          /* Sicherheits try-catch */
      int nr = 0;
      int tg;
                                                /*verlassenes Label suchen */
      for (int x = 0; x < 37; x++) {
        if (ltage[x].backgroundColor == Color.WHITE) {
          nr = x;
          break;
        }
        if ( x == 36)
          return;
      }
      Integer p1 = Integer.valueOf(ltage[nr].tag); 
      tg = p1.intValue();
                                                   /* evtl. keine Messe mehr*/
                                      /* Die Bedingung muss erweitert werden .
                                       * Es muss ein desable nach eine Ausgabe
                                       * für den gleichen Tag sein.
                                       * Nicht ein Löschen beim Tag-Wechsel */
      if ((setblack == true)       &&
    	  (ltage[nr].tagStdMesse == true))  {
        for (int x = 0; x < messen.length ; x++)  {
          if (messen[x].Tag.equals(new MesseKalender(monat.getYear(), monat.getMonth(),tg)))  {
                                               /* Messen eines Tages ändern */
                                                      /* Diesen Tag löschen */
        	  if ((eZeit[0].getText().equals("")) &&
                  (eZeit[1].getText().equals("")) &&
                  (eZeit[2].getText().equals("")) &&
                  (eZeit[3].getText().equals("")) &&
                  (eZeit[4].getText().equals("")) &&
                  (eZeit[5].getText().equals("")))  {
              ltage[nr].foregroundColor = Color.BLACK;
              ltage[nr].tagStdMesse = false;
//System.out.println("check_checkedChanged() keine Messe mehr Tag-Nr.=" + nr + " eZeit[0].getText()=" + eZeit[0].getText());
            }
          }
        }
      }
    }
    catch (Exception fehler)   {
      JOptionPane.showMessageDialog(this,
              "Die Änderung der Farbe konnten nicht oder vielleicht nur teilweise übernommen werden."  + lineSeparator + 
              "Prüfen Sie das bitte nach und seien Sie auf weitere Programmfehler gefasst."  + lineSeparator +
              fehler.toString(), 
              "Fehler", 
              JOptionPane.ERROR_MESSAGE);
      return;
    }
  }
  
  /**
   * Standardmessen aus der Datei "Standardmessen.txt" ( mit eigenem Format:
   *  z.B. "5<0<0<1<<18<0<4<2>6<0<0<0<<18<0<8<0>0<0<0........") 
   *  in Speicher einfüllen
   */
  /*========================================================================*/
  private void bStandard_click(Object source, ActionEvent e)  {
  /*========================================================================*/
    StandardMesse stdMesse[] = new StandardMesse[MinieSize.NUMBER_MESSEN];
    for (int x = 0; x < stdMesse.length; x++)
      stdMesse[x] = new StandardMesse();
    
    try  {                                         /* Sicherheits try-catch */
      boolean weiter = ltage_LostFocus();     /* letzte Eingaben übernehmen */
      if (weiter == false)
        return;
                                      /* 1.Teil Standarmessen öffnen        */
                                      /* Kopie aus StandardMessen.Oeffnen() */
      String datenkette = "";         /*zum Auslesen                        */
      int stu = 0;                    /* zum zwischenspeichern der Stunden  */
                                     /* Aus Datei "Standardmessen.txt" lesen*/
      try {
        datenkette = Utf8TextFiles.read(miniplaner.mypathstring + miniplaner.save5);
      }
      catch (IOException fehler)  {
        JOptionPane.showMessageDialog(this,
            "Fehler beim Laden der Datei " + miniplaner.mypathstring + miniplaner.save5 + lineSeparator + 
            "Wahrscheinlich liegt das daran, dass Sie noch gar keine Standardmessen erstellt haben." + lineSeparator + 
            "Andernfalls handelt es sich um einen echten Fehler. überprüfen Sie ob angegebene Datei verschoben wurde." + lineSeparator + 
            "Ist die Datei nicht auffindbar, so haben Sie alle Daten über die Standardmessen verloren." + lineSeparator + 
            "Ist die Datei durchaus vorhanden, so liegt ein komischer Fehler vor." + lineSeparator + 
            "Wenn Sie nun in diesem Fenster neue Standardmessen erstellen, " + lineSeparator + "" +
            "so wird das Programm wahrscheinlich wieder funktionieren, dafür sind Ihre alten weg." + lineSeparator + 
            "Wollen Sie das nicht, bitten Sie doch den Herren Programmierer um Unterstützung." + lineSeparator +
              fehler.toString(),
              "Vielleicht egal",
              JOptionPane.INFORMATION_MESSAGE);
        return;
      }
      for (int x = 0; x < stdMesse.length && !datenkette.equals(""); x++) {
        stdMesse[x].WoTag = Integer.valueOf(datenkette.substring(0,datenkette.indexOf("<"))).intValue();
        datenkette = datenkette.substring(datenkette.indexOf("<") +1);
        stdMesse[x].Tag = Integer.valueOf(datenkette.substring(0,datenkette.indexOf("<"))).intValue();
        datenkette = datenkette.substring(datenkette.indexOf("<") +1);
        stdMesse[x].Monat = Integer.valueOf(datenkette.substring(0,datenkette.indexOf("<"))).intValue();
        datenkette = datenkette.substring(datenkette.indexOf("<") +1);
        stdMesse[x].imMonat = Integer.valueOf(datenkette.substring(0,datenkette.indexOf("<"))).intValue();
        datenkette = datenkette.substring(datenkette.indexOf("<") +1);
        stdMesse[x].feiertag = datenkette.substring(0,datenkette.indexOf("<"));
        datenkette = datenkette.substring(datenkette.indexOf("<") +1);
        stu = Integer.valueOf(datenkette.substring(0,datenkette.indexOf("<"))).intValue();
        datenkette = datenkette.substring(datenkette.indexOf("<") +1);
        stdMesse[x].uhrzeit = new MesseKalender(2000,1,1,stu,Integer.valueOf(datenkette.substring(0,datenkette.indexOf("<"))).intValue());
        datenkette = datenkette.substring(datenkette.indexOf("<") +1);
        stdMesse[x].Soll.x = Integer.valueOf(datenkette.substring(0,datenkette.indexOf("<"))).intValue();
        datenkette = datenkette.substring(datenkette.indexOf("<") +1);
        stdMesse[x].Soll.y = Integer.valueOf(datenkette.substring(0,datenkette.indexOf(">"))).intValue();
        datenkette = datenkette.substring(datenkette.indexOf(">") +1);
      }
    }
    catch (Exception fehler)  {
      JOptionPane.showMessageDialog(this,
          "Fehler beim Einlesen der Standardmessen." +  lineSeparator + 
          "Fehler wahrscheinlichhervorgerufen durch Fehler in der Datei " + miniplaner.save5 +  lineSeparator + 
          "Es trat folgender Fehler auf:" + lineSeparator +
          fehler.toString(),
          "Fehler",
          JOptionPane.INFORMATION_MESSAGE);
      return;
    }
                                   /* zweiter Teil Standardmessen verwenden */
    MesseKalender isa;             /* jeweils zu untersuchender Tag         */
    MesseKalender ostern;          /* selbsterläuternd                      */
    int oa,ob,oc,od,oe;            /* zwischenwerte um Ostern zu berechnen  */
    String zuViele = "";
    int et;
    
    try {                                          /* Sicherheits try-catch */
                                  /* zunächst wird bestimmt, wann Ostern ist:
                                   * (Algorithmus nach H. Lichtenberg)      */
      oa = (int) (Math.floor(monat.getYear()/100));
      ob = monat.getYear()%19;
      oc = (int) (( 19*ob + 15 + Math.floor( (3*oa+3)/4 ) - Math.floor( (8*oa+13)/25 ) )%30);
                                   /* märzbezogenes Vollmonddatum; 
                                    * 32. März umrechnen in 1. April usw.:  */
      od = 21 + oc - (int) (Math.floor(oc/29) +  (Math.floor(oc/28) - Math.floor(oc/29) ) * Math.floor(ob/11));
                                   /* märzbezogenes Osterdatum;
                                    *  32. März umrechnen in 1. April usw.: */
      oe = (int) (od + 7 - (od - (7 - (monat.getYear() + Math.floor(monat.getYear()/4) + 2 - Math.floor( (3*oa+3)/4 ) ) %7) )%7);
      ostern = new MesseKalender(monat.getYear(),3,1).addDays(oe - 1);
      
                                                   /* Durchlauf durch Monat */
      for (int x = 0; x < 32; x++)  {
        isa = new MesseKalender(monat.getYear(), monat.getMonth(), 1);
        isa = isa.addDays(x);
                                   /* Im nächsten Monat wird nichts gemacht */
        if (isa.getMonth() != monat.getMonth())
          break;
        
                                 /* Durchlauf durch alle vorhandenen Messen */
        for (int y = 0; y < messen.length; y++)  {
                          /* zu diesem Tag gibts schon was oder auch nicht,
                           * jedenfalls solange weiterlaufen,
                           * bis Tag gefunden wurde oder klar ist,
                           * dass er noch nicht besetzt ist (messen ist ungeordnet!) */
          if ((messen[y].Tag.equals(isa)) ||
        	  (messen[y].Tag.equals(new MesseKalender(0))))  {
                                    /* Durchlauf durch alle Standard-Messen */
            for (int z = 0; z < stdMesse.length; z++)  {
                                         /* Durch alle Standardmessen durch */
              if (stdMesse[z].Soll.equals(new Point(-1,-1)))
                break;
                                   /* zunächst das wahrscheinlichste
                                    *  Ausscheidekriterium: Feiertage       */
              if (stdMesse[z].feiertag.equals("")                                                                 || //kein Feiertag
                 (stdMesse[z].feiertag.equals("Aschermittwoch") && isa.equals(ostern.addDays(-46)))               ||
                 (stdMesse[z].feiertag.equals("Gründonnerstag") && isa.equals(ostern.addDays(-3)))                ||
                 (stdMesse[z].feiertag.equals("Karfreitag") && isa.equals(ostern.addDays(-2)))                    ||
                 (stdMesse[z].feiertag.equals("Ostern") && (isa.equals(ostern) || isa.equals(ostern.addDays(1)))) ||
                 (stdMesse[z].feiertag.equals("Christi Himmelfahrt") && isa.equals(ostern.addDays(39)))           ||
                 (stdMesse[z].feiertag.equals("Pfingsten") && (isa.equals(ostern.addDays(49)) || isa.equals(ostern.addDays(50)))) ||
                 (stdMesse[z].feiertag.equals("Fronleichnam") && isa.equals(ostern.addDays(60))))
                                                     /* Wochentag richtig?  */
                if ((isa.getDayOfWeek() == stdMesse[z].WoTag) || 
                	(stdMesse[z].WoTag == 7))
                                                   /* Tag im Monat richtig? */
                  if ((isa.getDay() == stdMesse[z].Tag) || 
                	  (stdMesse[z].Tag == 0))
                                                     /* Monat richtig?      */
                    if ((isa.getMonth() == stdMesse[z].Monat) || 
                    	(stdMesse[z].Monat == 0))
                                           /* richtig vielter Tag im Monat? */
                      if ((stdMesse[z].imMonat == 0)       || /*egal wievielter */
                         ((stdMesse[z].imMonat == 1)    && 
                          (isa.getDay() < 8))              ||
                         ((stdMesse[z].imMonat == 2)    && 
                          (isa.getDay() > 7)            && 
                          (isa.getDay() < 15))             ||
                         ((stdMesse[z].imMonat == 3)    && 
                          (isa.getDay() > 14)           && 
                          (isa.getDay() < 22))             ||
                         ((stdMesse[z].imMonat == 4)    && 
                          (isa.getDay() > 21)           && 
                          (isa.getDay() < 29))             ||
                         ((stdMesse[z].imMonat == 5)   && 
                          (isa.getMonth() != isa.addDays(7).getMonth() )))  {
                               /* Standardmesse trifft auf aktuellen Tag zu */
                               /* ersten freien Eintrag suchen              */
                        for (int z2 = 0; z2 < messen[0].Zeit.length; z2++)  {
                          if (messen[y].Zeit[z2].equals(""))  {
                                                      /* stdMesse eintragen */
                            messen[y].Tag = isa;
                            if (stdMesse[z].uhrzeit.getMinute() < 10)
                              messen[y].Zeit[z2] = "" + stdMesse[z].uhrzeit.getHour() + ":0" +
                                                        stdMesse[z].uhrzeit.getMinute();
                            else
                              messen[y].Zeit[z2] = "" + stdMesse[z].uhrzeit.getHour() + ":" + 
                                                        stdMesse[z].uhrzeit.getMinute();
                            messen[y].Xviele[z2] = stdMesse[z].Soll.x;  /* Anz. Ministranten */
                            messen[y].Wviele[z2] = stdMesse[z].Soll.y;  /* Anz. für Weihrauch*/
                            break;         /*raus aus dem z2-for(nur in eine Zeile eintragen)*/
                          }
                                           /* Alle felder voll, diese Standardmesse
                                            * kann nicht mehr hinzugefügt werden*/
                          else if (z2 == messen[0].Zeit.length -1) {
                            zuViele = zuViele + isa.getDay() + ". " + isa.getMonth() + ". um " +
                                      stdMesse[z].uhrzeit.getHour() + ":" + 
                                      stdMesse[z].uhrzeit.getMinute() + " Uhr" + lineSeparator;
                          }
                        }
                      } 
            }             /* Ende for (int z = 0; z < stdMesse.length; z++) */
            break;        /* Ende Durchlauf durch alle vorhandenen Messen   */
          }
          else if (y == messen.length -1)   /* mehr tage sind nicht möglich */
            JOptionPane.showMessageDialog(this,
                "Noch mehr Tage gehen nicht in meinen Kopf! Und selbst jetzt sind's wohl schon zu viele!" + lineSeparator + 
                "Es wird schwer empfohlen den Miniplan abzuspecken.", 
                "Überlastung des Programms",
                JOptionPane.INFORMATION_MESSAGE);
        }
      }
                /* Es gab Tage, an denen mehr Standardmessen, als Platz war */
      if (!zuViele.equals(""))
        JOptionPane.showMessageDialog(this,
            "Am " + zuViele + "gab es Standardmessen, die kein Platz mehr hatten." + lineSeparator + 
            "Diese wurden einfach nicht eingetragen.", 
            "Zu viele Messen an einem Tag",
            JOptionPane.INFORMATION_MESSAGE);
        
      et = monat.getDayOfWeek();
      if (et == 0)
        et = 7;
                                 /* Die die bereits Daten haben rot anmalen */
      for (int x = 0; x < messen.length ; x++)  {
        if (messen[x].Tag.equals(new MesseKalender(0)))
          break;
        if (((messen[x].Tag.getMonth() == monat.getMonth()) && 
        	 (messen[x].Tag.getYear() == monat.getYear()))) {
          ltage[et - 2 + messen[x].Tag.getDay()].foregroundColor = Color.RED;
          ltage[et - 2 + messen[x].Tag.getDay()].tagStdMesse = true;
        }
      }
                                 /* Die Kästchen von Nr. 1 auffüllen        */
               /* ltage_click ruft _LostFocus auf, dieses soll nichts machen,
                * was es tut, wenn ein Kästchen weiß ist. Dies kann nicht sein,
                * da am Anfang dieser Prozedur Lost Focus aufgerufen wurde. */
//      ltage_Click(ltage[et-1]);
    
    }
    catch(Exception fehler)    {
      JOptionPane.showMessageDialog(this,
          "Fehler beim Versuch, die Standardmessen hinzuzufügen. " + lineSeparator + 
          "Es ist völlig unbekannt, welche Wirkungen dies haben kann, weshalb empfohlen wird das Fenster über Abbrechen zu schließen." + lineSeparator +
          fehler.toString(),
          "Fehler",
          JOptionPane.INFORMATION_MESSAGE);
      return;
    }
    tableKalender.selectAll();                       /* JTable neue Farben  */
    refreshCalendarTable();

  }

  /**
   * Beim Verlassen per OK:
   * letze änderungen (Lost_Focus) & Daten ins richtige Format bringen
   */
  /*========================================================================*/
  private void bOK_click(Object source, ActionEvent e)  {
  /*========================================================================*/
    int anz = 0;
    int uber = 0;
    
    try {                                          /* Sicherheits try-catch */
                                                     /* letzte änderungen   */
      if (ltage_LostFocus() == false) {
        this.setDialogResult(DialogResult.NONE);
        return;
      }
                      /* MessZeit messen in MesseKalender t_messen umformen */
      MessZeit kurz = new MessZeit();
                              /* +6 weil ein Tag bis zu 6 Messen haben kann */
      MesseKalender t_messen2[] = new MesseKalender[messen.length + messen[0].Zeit.length];
      Point p_Viele2[] = new Point[t_messen.length + messen[0].Zeit.length];
      String p_Kommentar2[] = new String[t_messen.length + messen[0].Zeit.length];
    
      for (int x = 0; x < t_messen2.length; x++)
        t_messen2[x] = new MesseKalender(0);
    
      if (!(messen[0].Tag.equals(new MesseKalender(0))))   {
        for (anz = 0; anz < messen.length; anz++) {
          if (messen[anz].Tag.equals(new MesseKalender(0)))
            break;                       /* anz ist die Anzahl der Messtage */
        }
                                                  /* Sortieren der Messtage */
        for (int x = 0; x < anz -1; x++)  {
          uber = x;
          for (int y = x + 1; y < anz; y++)      {
            if (messen[y].Tag.compareTo(messen[uber].Tag) == - 1) /* kleiner*/
              uber = y;
          }
          kurz = messen[x];
          messen[x] = messen[uber];
          messen[uber] = kurz;
        }
        uber = 0;
                                            /*eine Messe pro MesseKalender: */
        for (int x = 0; x < anz; x++)  {
          for (int y = 0; y < messen[0].Zeit.length; y++)  {
            if (!messen[x].Zeit[y].equals("")) {
              t_messen2[uber] = new MesseKalender(messen[x].Tag.getYear(), messen[x].Tag.getMonth(), messen[x].Tag.getDay(),
                      Integer.valueOf(messen[x].Zeit[y].substring(0,messen[x].Zeit[y].indexOf(":"))).intValue(),
                      Integer.valueOf(messen[x].Zeit[y].substring(messen[x].Zeit[y].indexOf(":") + 1)).intValue());
              p_Viele2[uber] = new Point(messen[x].Xviele[y], messen[x].Wviele[y]);
              p_Kommentar2[uber] = messen[x].Kommentar[y];
            
                         /* Nachsortieren der Uhrzeit (effektiver so,
                          * als Gesamtsortierung Datum & Uhrzeit)           */
                         /* höchstens y davor können den gleichen Tag haben */
              for (int z = 0; z < y; z++)  {
                if (uber -y +z < 0)      /* Ansonsten ArrayIndexOutOfBounds */
                  z = y - uber;
                                        /* wenn der weiter vorne größer ist */
                if (t_messen2[uber -y +z].compareTo(t_messen2[uber]) == 1) {
                                                     /* Tauschen:           */
                  MesseKalender kurzt = t_messen2[uber];
                  Point kurzp = p_Viele2[uber];
                  String kurzKommentar = p_Kommentar2[uber];
                  for (int z2 = y - 1; z2 >= z; z2--)  {
                    t_messen2[uber -y +z2 +1] = t_messen2[uber -y +z2];
                    p_Viele2[uber -y +z2 +1] = p_Viele2[uber -y +z2];
                    p_Kommentar2[uber -y +z2 +1] = p_Kommentar2[uber -y +z2];
                  }
                  t_messen2[uber -y +z] = kurzt;
                  p_Viele2[uber -y +z] = kurzp;
                  p_Kommentar2[uber -y +z] = kurzKommentar;
                  break;
                }
              }
              uber++;
            }
          }     
          if (uber >= MinieSize.NUMBER_MESSEN)  {
            JOptionPane.showMessageDialog(this,
                "Es sind im Programm nur maximal " + MinieSize.NUMBER_MESSEN+ " Messen vorgesehen. " + lineSeparator +
                "Alle Messen darüber hinaus werden deshalb gestrichen.",
                "Überlastung des überforderten Programms",
                JOptionPane.INFORMATION_MESSAGE);
            break;
          }
        }
        for (int x = 0; x < t_messen.length; x++)   {
          t_messen[x] = t_messen2[x];
          p_Viele[x] = p_Viele2[x];
          p_Kommentar[x] = p_Kommentar2[x];
        }
      }
      else                                         /* falls messen leer ist */
        t_messen[0] = new MesseKalender(0);
    }
    
    catch (Exception fehler)   {
      JOptionPane.showMessageDialog(this,
              "Beim übergeben der eingegebenen Daten an das Hauptfenster ist ein Fehler aufgetreten. "  + lineSeparator + 
              "Vielleicht können Sie Ihn dadurch lösen, dass Sie Ihre Eingaben auf Unsinn überprüfen,"  + lineSeparator +  
              "bei sehr vielen Messen wieder ein paar rausnehmen "  + lineSeparator + 
              "oder (theoretisch auch möglich, abgesehen davon, dass ich gar nicht weiß, wie dieser Fehler zustande kam), "  + lineSeparator + 
              "indem Sie alle Eingaben noch einmal anschauen (und bei Korrektheit nirgendwo etwas ändern!)."  + lineSeparator +
              fehler.toString(), 
              "Fehler", 
              JOptionPane.ERROR_MESSAGE);
      this.setDialogResult(DialogResult.NONE);
      return;
    }
  }


  /*========================================================================*/
  private void initFormKalender()  {
  /*========================================================================*/

    panel = new JPanel();
    getContentPane().add(panel);
    panel.setBackground(Color.lightGray);
    panel.setLayout(new BorderLayout()); 
   
    panel1 = new JPanel();
    lMonat.setFont(new Font(labelParameter.getSchriftart(), Font.BOLD, 
    		               (labelParameter.getSchriftgroesse() * 3) / 2));
    lMonat.setText("Dezember 2003");
    panel1.add(lMonat);
    
    bKleiner.setFont(new Font(labelParameter.getSchriftart(), Font.BOLD, 
    		                 (labelParameter.getSchriftgroesse() * 3) / 2));
    bKleiner.setText("<");
    bKleiner.setToolTipText("Einen Monat zurück (Alt+Pfeil links)");
    bKleiner.addActionListener(this);
    panel1.add(bKleiner);
    
    bGroesser.setFont(new Font(labelParameter.getSchriftart(), Font.BOLD, 
    		                  (labelParameter.getSchriftgroesse() * 3) / 2));
    bGroesser.setText(">");
    bGroesser.setToolTipText("Einen Monat weiter (Alt+Pfeil rechts)");
    bGroesser.addActionListener(this);
    panel1.add(bGroesser);
 
    panel2 = new JPanel();

    panel3 = new JPanel();
    gbl3 = new GridBagLayout();
    panel3.setLayout(gbl3);         /* Layoutmanager "GridBagLayout" setzen */
    bStandard.setText("Standardmessen");
    bStandard.setToolTipText("Standardmessen hinzufügen (Strg+M)");
    bStandard.addActionListener(this);
    gbc3 = setGbc(0, 7, 1, 1);    /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(bStandard, gbc3);
    panel3.add(bStandard);

    bOK.setText("Übernehmen & Schließen");
    bOK.setToolTipText("Daten übernehmen und Fenster schließen (Strg+Enter)");
    setDialogResult(DialogResult.OK);
    bOK.addActionListener(this);
    gbc3 = setGbc(1, 8, 1, 1);    /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(bOK, gbc3);
    panel3.add(bOK);
    
    bAbbr.setText("Abbrechen & Schließen");
    bAbbr.setToolTipText("Daten verwerfen und Fenster schließen (Esc)");
    bAbbr.addActionListener(this);
    gbc3 = setGbc(2, 8, 1, 1);    /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(bAbbr, gbc3);
    panel3.add(bAbbr);
     
    setDialogResult(DialogResult.CANCEL);
    addKeyboardShortcut(KeyEvent.VK_M, InputEvent.CTRL_DOWN_MASK,
                        "standardMasses", bStandard::doClick);
    addKeyboardShortcut(KeyEvent.VK_ENTER, InputEvent.CTRL_DOWN_MASK,
                        "acceptAndClose", bOK::doClick);
    addKeyboardShortcut(KeyEvent.VK_ESCAPE, 0,
                        "cancelAndClose", bAbbr::doClick);
    addKeyboardShortcut(KeyEvent.VK_LEFT, InputEvent.ALT_DOWN_MASK,
                        "previousMonth", bKleiner::doClick);
    addKeyboardShortcut(KeyEvent.VK_RIGHT, InputEvent.ALT_DOWN_MASK,
                        "nextMonth", bGroesser::doClick);
    addKeyboardShortcut(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK,
                        "newAppointment", this::beginAppointmentAtFocusedDay);
  }

  private void addKeyboardShortcut(int keyCode, int modifiers,
                                   String actionName, Runnable action) {
    InputMap inputMap = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
    ActionMap actionMap = getRootPane().getActionMap();
    inputMap.put(KeyStroke.getKeyStroke(keyCode, modifiers), actionName);
    actionMap.put(actionName, new AbstractAction() {
      private static final long serialVersionUID = 1L;

      public void actionPerformed(ActionEvent event) {
        action.run();
      }
    });
  }
  
  /**
   * Erstellen der Labels, für die Tagesauswahl
   */
  /*========================================================================*/
  private void initLabelsKalender()  {
  /*========================================================================*/
	for (int i = 0; i < ltage.length; i++)  {
	  ltage[i] = new CellTag();
	  ltage[i].tag = new String ("" + i);
	  ltage[i].backgroundColor = Color.GRAY;
	  ltage[i].foregroundColor = Color.WHITE;
	}
  }
  
  /*========================================================================*/ 
  private void initEdits()  {
  /*========================================================================*/
    //Alle Größenangaben, Textangaben, TabIndices... können nur vor Ort geändert werden

                                                              /* Checkboxen */
    for (int x = 0; x < check.length ; x++) {
      panelcheck[x] = new JPanel();
      panelcheck[x].setLayout(new FlowLayout(FlowLayout.LEFT, 4, 0));
      check[x] = new JCheckBox();
      check[x].setText("");
      check[x].setToolTipText("Eingabe \"Messezeit\" und \"Anzahl Ministranten\" ermöglichen bzw. Messe streichen");
      check[x].addItemListener(this);
    }
    
                                         /* Rest Edits zur MessZeit Eingabe */
    for (int x = 0; x < eZeit.length; x++)   {
      eZeit[x] = new JTextField(4);
      eZeit[x].setEnabled(false);
      eZeit[x].setText("");
      eZeit[x].setToolTipText("Zeit, z. B. 9, 930, 9:5 (9:50) oder 09:30");
      eZeit[x].addActionListener(event -> confirmInput());
    }
    
                                                     /* Anzahl Minies Edits */
    for (int x = 0; x < eViele.length; x++)  {
      eViele[x] = new JTextField(5);
      eViele[x].setEnabled(false);
      eViele[x].setText("");
      eViele[x].setToolTipText("Anzahl Ministranten und Ministranten für Weihrauch (nn nn)");
      eViele[x].addFocusListener(this);
      
      eKommentar[x] = new JTextField(15);
      eKommentar[x].setEnabled(false);
      eKommentar[x].setToolTipText("Zusatzkommentar zum Gottesdienst");
      eViele[x].addActionListener(event -> confirmInput());
      eKommentar[x].addActionListener(event -> confirmInput());
      
      panelcheck[x].add(check[x]);
      panelcheck[x].add(eZeit[x]);
      panelcheck[x].add(eViele[x]);
      panelcheck[x].add(eKommentar[x]);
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
   
  /*========================================================================*/
  public void actionPerformed(ActionEvent event)  {
  /*========================================================================*/  
    String cmd = event.getActionCommand();
    Object source = event.getSource();
//    System.out.println(cmd);
    if (cmd.equals("Standardmessen"))
      bStandard_click(source, event);
    else if (cmd.equals("Übernehmen & Schließen")) {
      bOK_click(source, event);
      setDialogResult(DialogResult.OK);
      endWindows();                                  /* Fenster schließen */
    }
    else if (cmd.equals("Abbrechen & Schließen")) {
      setDialogResult(DialogResult.CANCEL);
      endWindows();
    }
    else if (cmd.equals("<"))
      bKleiner_click(source, event);
    else if (cmd.equals(">"))
      bGroesser_click(source, event);
    else
      System.out.println(source.toString());
  }
  /*========================================================================*/
  public void itemStateChanged(ItemEvent event)  {
  /*========================================================================*/
    JCheckBox source = (JCheckBox)event.getSource();
/*
    int change = event.getStateChange();
    if (change == ItemEvent.SELECTED) {
      System.out.println(source.getText() + ": SELECTED");
    } else if (change == ItemEvent.DESELECTED) {
      System.out.println(source.getText() + ": DESELECTED");
    }
*/
    check_checkedChanged(source, event);
  }

  public void focusGained(FocusEvent event) {
  }

  public void focusLost(FocusEvent event) {
    for (int x = 0; x < eViele.length; x++) {
      if (event.getSource().equals(eViele[x])) {
        String anzahl = eViele[x].getText().trim();
        if (anzahl.matches("[0-9]+"))
          eViele[x].setText(anzahl + " 0");
        break;
      }
    }
  }
  
  /**
   * Paneltage Mouse-Bewegung
   *  mouseClicked(MouseEvent arg0) 
   *  mouseEntered(MouseEvent arg0) {
   *  mouseExited(MouseEvent arg0) {
   *  mousePressed(MouseEvent arg0) {
   *  mouseReleased(MouseEvent arg0) {
   *  @Override
   */
  /*========================================================================*/
  public void mouseClicked(MouseEvent event) {
  /*========================================================================*/
//    Object obj = event.getSource();
//    int ev = event.getID();
    Point point = event.getPoint();
    int row = tableKalender.rowAtPoint(point);
    int column= tableKalender.columnAtPoint(point);
    int nr = (row * wochentag.length) + column;      /* Position in Array   */
    if ((nr < 0)     ||
        (nr > 37))
    	return;
    String value = ltage [nr].tag;                   /* Tag des Monats      */
    if (value.equals(""))
      return;
//    System.out.println(" mouseClicked() (row,column): ("  + row + "," + column + ") Wert=" + value);
    deselect =  false;
    int tagNr = Integer.valueOf(value).intValue();   /* Tag als Zahl        */
    if ((tagNr > 0)  &&
        (tagNr < 32)) {
      ltage_Click(ltage[nr]);   
    }
  }
  /**
   * @Override
   */
  /*========================================================================*/
  public void mouseEntered(MouseEvent event) {
  /*========================================================================*/
/*	  
	Point point = event.getPoint();
    int row = tableKalender.rowAtPoint(point);
    int column= tableKalender.columnAtPoint(point);
    int nr = (row * wochentag.length) + column; 
    if ((nr < 0)     ||
        (nr > 37))
    	return;
    String value = ltage [nr].tag;
    if (value.equals(""))
      return;
    System.out.println("mouseEntered() (row,column): ("  + row + "," + column + ") Wert=" + value);
*/
  }
  /**
   * @Override
   */
  /*========================================================================*/
  public void mouseExited(MouseEvent event) {
  /*========================================================================*/
/*
	Point point = event.getPoint();
    int row = tableKalender.rowAtPoint(point);
    int column= tableKalender.columnAtPoint(point);
    int nr = (row * wochentag.length) + column; 
    if ((nr < 0)     ||
        (nr > 37))
    	return;
    String value = ltage [nr].tag;
    if (value.equals(""))
      return;
    System.out.println("mouseExited() (row,column): ("  + row + "," + column + ") Wert=" + value);
*/
  }

  public void mousePressed(MouseEvent event) {
  }

  public void mouseReleased(MouseEvent event) {
  }

  public void setWochentagColumn(DefaultTableColumnModel columnModel) {
    int columnWidth = 68;
    for (int i = 0; i < wochentag.length; i++) {
      TableColumn column = new TableColumn(i, columnWidth);
      column.setHeaderValue(wochentag[i]);
      columnModel.addColumn(column);
    }
  }

  public void showTableKaleder(JPanel targetPanel) {
    DefaultTableColumnModel columnModel = new DefaultTableColumnModel();
    columnModel.setColumnMargin(labelParameter.getBreiteabstand());
    setWochentagColumn(columnModel);

    tableKalender = new JTable(new MyTableKalenderModel(), columnModel);
    tableKalender.setToolTipText("Enter: Neuen Termin für den ausgewählten Tag beginnen (Strg+N im ganzen Fenster)");
    tableKalender.setFont(new Font(labelParameter.getSchriftart(), Font.PLAIN,
                                   labelParameter.getSchriftgroesse()));
    tableKalender.setRowHeight(labelParameter.getFeldhoehe());
    tableKalender.setRowMargin(labelParameter.getHoeheabstand());
    tableKalender.setGridColor(Color.RED);
    tableKalender.setColumnSelectionAllowed(true);
    tableKalender.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    tableKalender.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

    JScrollPane scroll = new JScrollPane(tableKalender);
    JTableHeader tableHeader = tableKalender.getTableHeader();
    FontMetrics fontMetrics = getFontMetrics(tableHeader.getFont());
    Dimension tableSize = tableKalender.getPreferredSize();
    scroll.setPreferredSize(new Dimension(tableSize.width,
        tableSize.height + fontMetrics.getHeight() + 3));
    tableKalender.setDefaultRenderer(Object.class, new ColoredTableCellRenderer());
    tableKalender.addMouseListener(this);
    InputMap inputMap = tableKalender.getInputMap(JComponent.WHEN_FOCUSED);
    ActionMap actionMap = tableKalender.getActionMap();
    inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "newAppointment");
    actionMap.put("newAppointment", new AbstractAction() {
      private static final long serialVersionUID = 1L;

      public void actionPerformed(ActionEvent event) {
        beginAppointmentAtFocusedDay();
      }
    });
    targetPanel.add(scroll, BorderLayout.CENTER);
  }

  private void refreshCalendarTable() {
    if (tableKalender == null)
      return;
    ((AbstractTableModel) tableKalender.getModel()).fireTableDataChanged();
    tableKalender.revalidate();
    tableKalender.repaint();
    tableKalender.getTableHeader().repaint();
  }

  public boolean getDialogResult() {
    return dialogResult == DialogResult.OK;
  }

  public void setDialogResult(int result) {
    dialogResult = result;
  }

  class MyTableKalenderModel extends AbstractTableModel {
    private static final long serialVersionUID = 1L;

    public int getRowCount() {
      return NUMBER_DAY_ROWS;
    }

    public int getColumnCount() {
      return wochentag.length;
    }

    public Object getValueAt(int row, int column) {
      if (row < 0 || row >= NUMBER_DAY_ROWS ||
          column < 0 || column >= wochentag.length) {
        return null;
      }
      return ltage[row * wochentag.length + column].tag;
    }

    public void setValueAt(Object value, int row, int column) {
    }

    public boolean isCellEditable(int row, int column) {
      return false;
    }
  }

  public class ColoredTableCellRenderer implements TableCellRenderer {
    private final Color lightBlue = new Color(160, 160, 255);
    private final Color lightRed = new Color(255, 160, 125);

    public Component getTableCellRendererComponent(JTable table, Object value,
        boolean isSelected, boolean hasFocus, int row, int column) {
      CellTag cell = ltage[row * wochentag.length + column];
      String text = (String)value;
      if (text != null) {
        if (text.length() == 1) {
          text = "   " + text;
        } else if (text.length() == 2) {
          text = "  " + text;
        }
      }

      JLabel label = new JLabel(text);
      label.setOpaque(true);
      label.setBorder(BorderFactory.createEtchedBorder());
      Font tableFont = table.getFont();
      label.setFont(new Font(tableFont.getName(), Font.BOLD,
                             tableFont.getSize() * 4 / 3));
      label.setForeground(cell.foregroundColor);
      if (isSelected && !cell.tag.equals("")) {
        label.setBackground(cell.tagStdMesse ? lightBlue : lightRed);
      } else {
        label.setBackground(cell.backgroundColor);
      }
      return label;
    }
  }

  class MessZeit {
    MesseKalender Tag = new MesseKalender(0);
    String[] Zeit = new String[MinieSize.NUMBER_DAY_MESSEN];
    int[] Xviele = new int[MinieSize.NUMBER_DAY_MESSEN];
    int[] Wviele = new int[MinieSize.NUMBER_DAY_MESSEN];
    String[] Kommentar = new String[MinieSize.NUMBER_DAY_MESSEN];
  }

  class CellTag {
    String tag;
    boolean tagStdMesse;
    Color backgroundColor;
    Color foregroundColor;
  }
}