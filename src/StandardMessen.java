/* StandardMessen.java */

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

import java.io.IOException;
 
 /**
  */
/*--------------------------------------------------------------------------*/
public class StandardMessen extends JDialog implements ActionListener,
                                                       ItemListener {
/*--------------------------------------------------------------------------*/
  private static final long serialVersionUID = 1L;
                              /** Array für die aktuellen StandardMessen:
                               *  Achtung: Die 50-Beschränkung wird 
                               *  in Kalender.bStandard wiederholt          */
  private StandardMesse stdMesse[] = new StandardMesse[MinieSize.NUMBER_MESSEN];
                              /** Hauptklasse                               */
  private Miniplaner miniplaner = null;
                              /** Label-Object um Ansicht-Parameter zu holen*/
  private MessenMiniesLabel labelParameter = null;
                              /** Return-Wert als int Wert                  */
  private int dialogResult;
                              /** Zeilenende                                */
  private String lineSeparator;
                                        /* Oberfläche Objekte               */
  private JButton bSchliessen = new JButton();
  private DefaultListModel liste = new DefaultListModel();
  private JList listBox = new JList(liste);
  private JComboBox comboWoTag = new JComboBox();
  private JComboBox comboTag = new JComboBox();
  private JComboBox comboMonat = new JComboBox();
  private JComboBox comboWeiteres = new JComboBox();
  private JButton bOK = new JButton();
  private JLabel lUeberschrift = new JLabel();
  private JTextField eUhrzeit = new JTextField(2);
  private JTextField eMiniZahl = new JTextField(2);
  
  /*========================================================================*/    
  public StandardMessen(JFrame owner, String title)    {
  /*========================================================================*/
    super(owner, title, true);
    miniplaner = (Miniplaner)owner;
    lineSeparator = System.getProperty("line.separator");
  }
  
  /**
   * Dialog Start
   */
  /*========================================================================*/
  public void startStandardMessen(String status) {
  /*========================================================================*/
	labelParameter = miniplaner.getLabelParameter();
    initFormMesse(status);        
        
    for (int x = 0; x < stdMesse.length; x++)
      stdMesse[x] = new StandardMesse();
        
    OeffnenMesse();
    listBoxAktualisieren();
    if (status.equals("Neu"))
      bNeu_click();
    else if (status.equals("Löschen"))
      bLoeschen_click();
    else {
      JOptionPane.showMessageDialog(this,
          "Dieses Fenster nicht angezeigt werden, da die Funktion : " + status + lineSeparator +
          " nicht implementiert ist",
          "Fehler",
          JOptionPane.ERROR_MESSAGE);
      setDialogResult(DialogResult.CANCEL);
      endWindows();
    }
  }

  /**
   * StandardMessen Fenster schließen
  */
  /*========================================================================*/
  private void endWindows()    {
  /*========================================================================*/
    setVisible(false);                               /* Fenster unsichtbar  */
    dispose();                               /* Windows Resources freigeben */ 
  }
  
  /**
   * Fenster Ansicht darauf einstellen, dass neue Messen eingegeben werden sollen
   */
  /*========================================================================*/
  private void bNeu_click()    {
  /*========================================================================*/
    try {                                          /* Sicherheits try-catch */
      lUeberschrift.setText("Neu");
      listBox.setEnabled(false);
        
      comboWoTag.setEnabled(true);
      comboWoTag.setSelectedIndex(0);
      comboTag.setEnabled(true);
      comboTag.setSelectedIndex(0);
      comboMonat.setEnabled(true);
      comboMonat.setSelectedIndex(0);
      comboWeiteres.setEnabled(true);
      comboWeiteres.setSelectedIndex(0);
      eUhrzeit.setEnabled(true);
      eUhrzeit.setText("");
      eMiniZahl.setEnabled(true);
      eMiniZahl.setText("");
//        comboWoTag.select();
    }
    catch (Exception fehler)    {
      JOptionPane.showMessageDialog(this,
          "Sehr erstaunlicher Fehler beim Versuch, die entsprechenden Felder korrekt voreinzustellen. " + lineSeparator + 
          "Schließen Sie bitte dieses Fenster." + lineSeparator +
           fehler.toString(),
          "Fehler",
          JOptionPane.INFORMATION_MESSAGE);
      return;
    }
  }
    
    /**Fenster Ansicht darauf einstellen, dass gelöscht werden soll
     */
  /*========================================================================*/
  private void bLoeschen_click()    {
  /*========================================================================*/
    try {                                          /* Sicherheits try-catch */
      lUeberschrift.setText("Löschen");
      listBox.setEnabled(true);
      comboWoTag.setEnabled(false);
      comboTag.setEnabled(false);
      comboMonat.setEnabled(false);
      comboWeiteres.setEnabled(false);
      eUhrzeit.setEnabled(false);
      eMiniZahl.setEnabled(false);
        
      if (listBox.getSelectedIndex() != 0)
        listBox.setSelectedIndex(0);
      else {
        comboWoTag.setSelectedIndex(0);
        comboTag.setSelectedIndex(0);
        comboMonat.setSelectedIndex(0);
        comboWeiteres.setSelectedIndex(0);
        eUhrzeit.setText("");
        eMiniZahl.setText("");
      }
    }
    catch (Exception fehler) {
      JOptionPane.showMessageDialog(this,
          "Sehr erstaunlicher Fehler beim Versuch, die entsprechenden Felder korrekt voreinzustellen. " + lineSeparator + 
          "Schließen Sie bitte dieses Fenster." + lineSeparator +
           fehler.toString(),
          "Fehler",
          JOptionPane.INFORMATION_MESSAGE);
      return;
    }
  }

  /**
   * Messe erzeugen oder löschen
   */
  /*========================================================================*/
  private void bOK_click(Object source, ActionEvent e)    {
  /*========================================================================*/
    try {                                          /* Sicherheits try-catch */
                                  /* Es soll eine neue Messe erzeugt werden */
      if (lUeberschrift.getText().equals("Neu")) {
                    /* Nur wenn Eingaben korrekt sind etwas tun, sonst nichts,
                     * da Fehlermeldung in EingabePrufen                    */
        if (EingabePrufen())  {
          int anz = 0;
          int dopp;
          String zeit;
                            /* Anzahl der existierenden Messen herausfinden */
          for (; anz < stdMesse.length; anz++)
            if (stdMesse[anz].Soll.equals(new Point(-1,-1)))
              break;
                                        /* bereits existieren maximal viele */
          if (anz == stdMesse.length -1 && !stdMesse[anz].Soll.equals(new Point(-1,-1))) {
            JOptionPane.showMessageDialog(this,
                "In diesem Programm können nur " + stdMesse.length + " verschiedene Standardmessen eingegeben werden.",
                "Overload",
                JOptionPane.INFORMATION_MESSAGE);
            return;
          }
                                                   /* Neue Messe erschaffen */
                                                   /* Wochentag             */
          if (comboWoTag.getSelectedIndex() != 0 && comboWoTag.getSelectedIndex() != 7)
            stdMesse[anz].WoTag = comboWoTag.getSelectedIndex();
          else if (comboWoTag.getSelectedIndex() == 0)
            stdMesse[anz].WoTag = 7;
          else if (comboWoTag.getSelectedIndex() == 7)
            stdMesse[anz].WoTag = 0;
                                                     /* Tag im Monat       */
          stdMesse[anz].Tag = comboTag.getSelectedIndex();
                                                     /* Monat              */
          stdMesse[anz].Monat = comboMonat.getSelectedIndex();
                                           /* sovielter Wochentag im Monat */
          if (comboWeiteres.getSelectedItem().equals("keine"))
            stdMesse[anz].imMonat = 0;
          else if (comboWeiteres.getSelectedItem().equals("1. im Monat"))
            stdMesse[anz].imMonat = 1;
          else if (comboWeiteres.getSelectedItem().equals("2. im Monat"))
            stdMesse[anz].imMonat = 2;
          else if (comboWeiteres.getSelectedItem().equals("3. im Monat"))
            stdMesse[anz].imMonat = 3;
          else if (comboWeiteres.getSelectedItem().equals("4. im Monat"))
            stdMesse[anz].imMonat = 4;
          else if (comboWeiteres.getSelectedItem().equals("letzter im Monat"))
            stdMesse[anz].imMonat = 5;
                                                     /* Feiertage           */
          else    {
            stdMesse[anz].imMonat = 0;
            stdMesse[anz].feiertag = (String) comboWeiteres.getSelectedItem();
          }
                                                     /* Uhrzeit             */
          zeit = eUhrzeit.getText().trim();
          dopp = zeit.indexOf(":");
          stdMesse[anz].uhrzeit = new MesseKalender(2000,1,1,Integer.valueOf(zeit.substring(0,dopp)).intValue(),
                                                             Integer.valueOf(zeit.substring(dopp +1)).intValue());
                
                                                     /* MiniZahl            */
          zeit = eMiniZahl.getText().trim();
          dopp = zeit.indexOf(" ");
          if (dopp == -1)
            stdMesse[anz].Soll = new Point(Integer.valueOf(zeit).intValue(), 0);
          else
            stdMesse[anz].Soll = new Point(Integer.valueOf(zeit.substring(0,dopp)).intValue(),
                                           Integer.valueOf(zeit.substring(dopp +1)).intValue());
                    
          SpeichernMesse();
          listBoxAktualisieren();
          bNeu_click();
        }
      }
      else {                                     /* Es soll gelöscht werden */
                                          /* Wenn gar keiner angeklickt ist */
        if (listBox.getSelectedIndex() == -1)
          JOptionPane.showMessageDialog(this,
              "Guten Morgen." + lineSeparator + 
              "Bevor Sie löschen, sollten sie vielleicht auch bestimmen, welchen Eintrag.",
              "Nähere Infos erwünscht.",
              JOptionPane.INFORMATION_MESSAGE);
        else {                             /* Wenn schon jemand angeklick ist */
                                                      /* Sicherheitsabfrage */
          int antw = JOptionPane.showConfirmDialog(this,
                         "Soll " + listBox.getSelectedValue() + " wirklich gelöscht werden?",
                         "Sicherheitsabfrage",
                         JOptionPane.YES_NO_OPTION);
          if (antw == DialogResult.NO)
            return;
                                                     /* Eintrag löschen     */
          for (int x = listBox.getSelectedIndex(); x < stdMesse.length -1; x++)    {
            stdMesse[x] = stdMesse[x+1];
          }
          stdMesse[stdMesse.length -1] = new StandardMesse();
                    
          SpeichernMesse();
          listBoxAktualisieren();
          bLoeschen_click();
        }
      }
    }
    catch (Exception fehler)        {
      JOptionPane.showMessageDialog(this,
          "Das Erstellen/Löschen hat nicht funktioniert." + lineSeparator + 
          "Gucken Sie's sich am besten im oberen Listenfeld an, ob sich überhaupt etwas geändert hat." + lineSeparator + 
          "Allerdings ist nun nicht mehr garantiert, dass Abspeicherung und Anzeige übereinstimmen (Beachte vorige Meldung)." + lineSeparator + 
          "Kurzum: Am einfachsten ist es den ganzen Miniplaner zu schließen und zu hoffen, dass er wieder geöffnet werden kann." + lineSeparator + 
          "Sollte dies nicht funktionieren hilft nur der Hilfeschrei, sollte man ihn wieder öffnen können und nur die Standardmessen nicht funktionieren," + lineSeparator + 
          "hilft es sicherlich diese alle zu löschen (Datei: " + miniplaner.mypathstring + miniplaner.save5 + ")," + lineSeparator + 
          "einzelne, u.U. fehlerhaft Einträge zu löschen (wenn überhaupt möglich) oder wiederum jmdn. zu Hilfe zu rufen.",
          "Fehler",
           JOptionPane.INFORMATION_MESSAGE);
      return;
    }
  }
  
  /*========================================================================*/    
  private boolean EingabePrufen()    {
  /*========================================================================*/
    try {                                          /* Sicherheits try-catch */
                                      /* Zunächst: sind ComboBoxen stimmig? */
      if (comboWeiteres.getSelectedItem().equals("keine")) {
                       /* Diese Abfrage nur,
                        * damit die anderen nicht durchlaufen werden müssen */
      }
      else if((comboWeiteres.getSelectedItem().equals("1. im Monat")      ||
               comboWeiteres.getSelectedItem().equals("2. im Monat")      ||
               comboWeiteres.getSelectedItem().equals("3. im Monat")      ||
               comboWeiteres.getSelectedItem().equals("4. im Monat")      ||
               comboWeiteres.getSelectedItem().equals("letzter im Monat"))  &&
               comboWoTag.getSelectedIndex() == 0)    {
        JOptionPane.showMessageDialog(this,
            "Sie sollten bei dieser Einstellung der weiteren Einschränkungen einen Wochentag wählen",
            "Falsche Eingabe",
            JOptionPane.INFORMATION_MESSAGE);
        return(false);
      }
      else if ((comboWeiteres.getSelectedItem().equals("Aschermittwoch")      ||
                comboWeiteres.getSelectedItem().equals("Gründonnerstag")      ||
                comboWeiteres.getSelectedItem().equals("Karfreitag")          ||
                comboWeiteres.getSelectedItem().equals("Christi Himmelfahrt") ||
                comboWeiteres.getSelectedItem().equals("Fronleichnam"))         &&
              (!comboWoTag.getSelectedItem().equals("egal")                   ||
               !comboTag.getSelectedItem().equals("egal")                     ||
               !comboMonat.getSelectedItem().equals("egal")))    {
        JOptionPane.showMessageDialog(this,
            "Bei Aschermittwoch, Gründonnerstag, Karfreitag, Christi Himmelfahrt und Fronleichnam" + lineSeparator + 
            "müssen alle darüberstehenden Einträge \"egal\" lauten," + lineSeparator + 
            "da weitere Einschränkungen nicht sinnvoll sind.",
            "Problem überbestimmt",
            JOptionPane.INFORMATION_MESSAGE);
        return(false);
      }
      else if ((comboWeiteres.getSelectedItem().equals("Ostern")      ||
                comboWeiteres.getSelectedItem().equals("Pfingsten"))    &&
             ((!comboWoTag.getSelectedItem().equals("egal")         &&
               !comboWoTag.getSelectedItem().equals("Montag")       &&
               !comboWoTag.getSelectedItem().equals("Sonntag"))       ||
               !comboTag.getSelectedItem().equals("egal")             ||
               !comboMonat.getSelectedItem().equals("egal")))    {
        JOptionPane.showMessageDialog(this,
            "Bei Ostern und Pfingsten sind nur die Einstellungen \"Montag\", \"Sonntag\" und \"egal\" erlaubt.",
            "Problem überbestimmt",
            JOptionPane.INFORMATION_MESSAGE);
        return(false);
      }
                                     /* Überprüfen von Uhrzeit und MiniZahl */
      if (eUhrzeit.getText().trim().equals("") ||
          eMiniZahl.getText().trim().equals("")) {
        JOptionPane.showMessageDialog(this,
            "Die Uhrzeit, zu der die Messe beginnen soll," + lineSeparator + 
            "sowie die Anzahl der aufzustellenden Ministranten" + lineSeparator + 
            "muss stets angegeben werden.",
            "Fehlende Eingabe", 
             JOptionPane.INFORMATION_MESSAGE);
        return(false);
      }
                                      /* Folgende try-catches sind weitgehend
                                      *  aus Kalender.EingabePrufen kopiert */
      try {                            /* Fehler von hier entstehen 
                                        * bei falscher Benutzereingabe      */
                                       /* Ist die Zeitangabe richtig lang und
                                        *  hat sie einen Doppelpunkt?       */
        String test = eUhrzeit.getText();
        int dopp = test.indexOf(":");
        if ((dopp != 1 && dopp != 2)                 ||
        	(test.substring(dopp + 1).length() != 2))    {
          NumberFormatException fehler = new NumberFormatException();
          throw fehler;
        }
                                           /* kommen auch bloß Ziffern vor? */
        int test2 = Integer.valueOf(test.replace(':','1')).intValue();
        if (test2 <= 0)    {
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
                          /* Dann müsste ja eine Formatierung in Zeit klappen?
                           * Fehlerursche hier zB zu große Zahlen           */
        MesseKalender t_test = new MesseKalender(2000,1,1,Integer.valueOf(test.substring(0,dopp)).intValue(),
                                                          Integer.valueOf(test.substring(dopp +1)).intValue());
      }
      catch (NumberFormatException nffehler)    {
        JOptionPane.showMessageDialog(this,
            "Die Angabe \"" + eUhrzeit.getText() + "\" ist keine gültige Zeitangabe in der Form hh:mm.",
            "Falsche Eingabe",
            JOptionPane.INFORMATION_MESSAGE);
        eUhrzeit.setText("");
        return(false);
      }
                                     /* Überprüfen der angegebenen Minizahl */
      try    {
                                           /* Es kommt kein Leerzeichen vor */
        int test;
        if (eMiniZahl.getText().trim().indexOf(" ") == -1)    {
          test = Integer.valueOf(eMiniZahl.getText().trim()).intValue();
        }
        else {                  /* Es kommt mindenstens ein Leerzeichen vor */
          String zahlen = eMiniZahl.getText().trim();
          int dopp = zahlen.indexOf(" ");
          test = Integer.valueOf(zahlen.substring(0,dopp)).intValue();
          if ((test >= 0)   &&
        	  (test <= MinieSize.NUMBER_MINIES))
            test = Integer.valueOf(zahlen.substring(dopp + 1)).intValue();
         }
        if (( test < 0)       ||
        	(test > MinieSize.NUMBER_MINIES))	
          throw (new NumberFormatException());
      }
      catch ( NumberFormatException nffehler ) {
        JOptionPane.showMessageDialog(this,
            "Die Angabe \"" + eMiniZahl.getText() + "\" ist keine gültige Ministrantenzahlangabe in der Form xx ww",
            "Falsche Eingabe",
            JOptionPane.INFORMATION_MESSAGE);
        eMiniZahl.setText("");
        return(false);
      }                
      return(true);
    }
    catch (Exception fehler){
      JOptionPane.showMessageDialog(this,
          "Fehler beim Überprüfen der Eingaben aufgetreten." + lineSeparator + 
          "Verändern Sie bitte alle Einstellungen" + lineSeparator + 
          "(u.U. auf etwas, was Sie gleich wieder löschen werden) und probieren nochmal." + lineSeparator +
          fehler.toString(), 
          "Fehler",
          JOptionPane.INFORMATION_MESSAGE);
      return(false);
    }
  }
  
  /*========================================================================*/    
  private void listBoxAktualisieren()    {
  /*========================================================================*/
    String wotag = "", 
    tag = "",
    monat = "",
    imMonat = "",
    minute = "";

    try {                                          /* Sicherheits try-catch */
      liste.clear();
      for (int x = 0; x < stdMesse.length; x++)    {
        if (stdMesse[x].Soll.equals(new Point(-1,-1)))
          break;
                                                     /* Wochentag           */
        if (stdMesse[x].WoTag == 0)
          wotag = "So.";
        else if (stdMesse[x].WoTag == 1)
          wotag = "Mo.";
        else if (stdMesse[x].WoTag == 2)
          wotag = "Di.";
        else if (stdMesse[x].WoTag == 3)
          wotag = "Mi.";
        else if (stdMesse[x].WoTag == 4)
          wotag = "Do.";
        else if (stdMesse[x].WoTag == 5)
          wotag = "Fr.";
        else if (stdMesse[x].WoTag == 6)
          wotag = "Sa.";
        else if (stdMesse[x].WoTag == 7)
          wotag = "";
                                                     /* Tag                 */
        if (stdMesse[x].Tag == 0)
          tag = "";
        else
          tag = "" + stdMesse[x].Tag + ". ";
                                                     /* Monat                */
        if (stdMesse[x].Monat == 0)
          monat = "";
        else if (stdMesse[x].Monat == 1)
          monat = "Januar";
        else if (stdMesse[x].Monat == 2)
          monat = "Februar";
        else if (stdMesse[x].Monat == 3)
          monat = "März";
        else if (stdMesse[x].Monat == 4)
          monat = "April";
        else if (stdMesse[x].Monat == 5)
          monat = "Mai";
        else if (stdMesse[x].Monat == 6)
          monat = "Juni";
        else if (stdMesse[x].Monat == 7)
          monat = "Juli";
        else if (stdMesse[x].Monat == 8)
          monat = "August";
        else if (stdMesse[x].Monat == 9)
          monat = "September";
        else if (stdMesse[x].Monat == 10)
          monat = "Oktober";
        else if (stdMesse[x].Monat == 11)
          monat = "November";
        else if (stdMesse[x].Monat == 12)
          monat = "Dezember";
                                                     /* sovielte im Monat   */
        if (stdMesse[x].imMonat == 0)
          imMonat = "";
        else if (stdMesse[x].imMonat == 1)
          imMonat = "nur der erste im Monat";
        else if (stdMesse[x].imMonat == 2)
          imMonat = "nur der letzte im Monat";
        else if (stdMesse[x].imMonat == 3)
          imMonat = "nur der dritte im Monat";
        else if (stdMesse[x].imMonat == 4)
          imMonat = "nur der vierte im Monat";
        else if (stdMesse[x].imMonat == 5)
          imMonat = "nur der letzte im Monat";
                                          /* Bei Minuten uU Null vorsetzen: */
        if (stdMesse[x].uhrzeit.getMinute() < 10)
          minute = "0" + stdMesse[x].uhrzeit.getMinute();
        else
          minute = "" + stdMesse[x].uhrzeit.getMinute();
            

         liste.addElement(wotag + ", " + tag + ", " + monat + ", " + 
                          imMonat + stdMesse[x].feiertag + "; " + 
                          stdMesse[x].uhrzeit.getHour() + ":"  + minute + ", " + 
                          stdMesse[x].Soll.x + " " + stdMesse[x].Soll.y);
      }
    }
    catch (Exception fehler) {
      JOptionPane.showMessageDialog(this,
          "Überraschenderweise Fehler beim Aktualisieren des obigen Listenfeldes. " + lineSeparator + 
          "Vorauss. nicht gefährlich. Schließen Sie doch einfach dieses Fenster, dann müsste alles wieder gehen." + lineSeparator + 
          fehler.toString(),
          "Fehler",
      JOptionPane.INFORMATION_MESSAGE);
      return;
    }
  }
  /**
   * Speichern in die Datei "Standardmessen.txt" mit eigenem Format:
   *  z.B. "5<0<0<1<<18<0<4<2>6<0<0<0<<18<0<8<0>0<0<0........"
   */
  /*========================================================================*/    
  private void SpeichernMesse()    {
  /*========================================================================*/
    String datenkette = new String();
        
    try {                                          /* Sicherheits try-catch */
                                     /* Umwandeln in abspeicherbares Format */
      for (int x = 0; x < stdMesse.length; x++)    {
        if (stdMesse[x].Soll.equals(new Point(-1,-1)))
          break;
        datenkette = datenkette + stdMesse[x].WoTag;
        datenkette = datenkette + "<";
        datenkette = datenkette + stdMesse[x].Tag;
        datenkette = datenkette + "<";
        datenkette = datenkette + stdMesse[x].Monat;
        datenkette = datenkette + "<";
        datenkette = datenkette + stdMesse[x].imMonat;
        datenkette = datenkette + "<";
        datenkette = datenkette + stdMesse[x].feiertag;
        datenkette = datenkette + "<";
        datenkette = datenkette + stdMesse[x].uhrzeit.getHour();
        datenkette = datenkette + "<";
        datenkette = datenkette + stdMesse[x].uhrzeit.getMinute();
        datenkette = datenkette + "<";
        datenkette = datenkette + stdMesse[x].Soll.x;  /* Anz. Ministranten */
        datenkette = datenkette + "<";
        datenkette = datenkette + stdMesse[x].Soll.y;  /* Anz. für Weihrauch*/
        datenkette = datenkette + ">";
      }
      try    {
        Utf8TextFiles.write(miniplaner.mypathstring + miniplaner.save5, datenkette);
      }    
      catch (IOException fehler)    {
        JOptionPane.showMessageDialog(this,
            "Fehler beim Speichern der Datei " + miniplaner.mypathstring + miniplaner.save5 + lineSeparator + 
            fehler.toString(),
            "Großes Problem",
            JOptionPane.INFORMATION_MESSAGE);
      }
    }
    catch (Exception fehler) {
      JOptionPane.showMessageDialog(this,
          "Die Datei " + miniplaner.mypathstring + miniplaner.save5 + " konnte nicht richtig gespeichert werden." + lineSeparator + 
          "Überprüfen Sie ggf. selbst, ob diese Datei überhaupt existiert." + lineSeparator + 
          "Es ist recht wahrscheinlich, dass das Verwenden der Standardmessen zu einem Fehler führen wird." + lineSeparator + 
          "Sie haben jetzt die Möglichkeiten, das Speichern nochmals zu probieren (vielleicht, nachdem sie rückgängig gemacht haben," + lineSeparator + 
          "woran es liegen könnte), es einfach dabei zu belassen und wenn das Verwenden der Standardmessen tatsächlich weitere Fehler hervorruft," + lineSeparator + 
          "die ganze oben genannte Datei zu löschen (Datenverlust) oder aber jemanden hinzuziehen, der dem Problem gewachsen ist." + lineSeparator + 
          fehler.toString(),
          "Fehler", 
          JOptionPane.INFORMATION_MESSAGE);
    }
  }
    
    //Achtung: Kopie in Kalender
  /*========================================================================*/
  private void OeffnenMesse()    {
  /*========================================================================*/
    String datenkette = "";                          /* zum Auslesen        */
    int stu = 0;                       /* zum zwischenspeichern der Stunden */
        
    try {                                          /* Sicherheits try-catch */
                                                     /*Aus Datei lesen      */
      try {
        datenkette = Utf8TextFiles.read(miniplaner.mypathstring + miniplaner.save5);
      }
      catch (IOException fehler) {
        JOptionPane.showMessageDialog(this,
            "Fehler beim Laden der Datei " + miniplaner.mypathstring + miniplaner.save5 + lineSeparator + 
            "Wahrscheinlich liegt das daran, dass Sie noch gar keine Standardmessen erstellt haben." + lineSeparator + 
            "Andernfalls handelt es sich um einen echten Fehler." + lineSeparator + 
            "Überprüfen Sie ob angegebene Datei verschoben wurde." + lineSeparator + 
            "Ist die Datei nicht auffindbar, so haben Sie alle Daten über die Standardmessen verloren." + lineSeparator + 
            "Ist die Datei durchaus vorhanden, so liegt ein komischer Fehler vor." + lineSeparator + 
            "Wenn Sie nun in diesem Fenster neue Standardmessen erstellen, so wird das Programm wahrscheinlich wieder funktionieren, dafür sind Ihre alten weg." + lineSeparator + 
            "Wollen Sie das nicht, bitten Sie doch den Herren Programmierer um Unterstützung." + lineSeparator + 
            fehler.toString(),
            "Vielleicht egal",
        JOptionPane.INFORMATION_MESSAGE);
        return;
      }
      for (int x = 0; x < stdMesse.length && !datenkette.equals(""); x++)    {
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
    catch (Exception fehler)        {
      JOptionPane.showMessageDialog(this,
          "Die Datei " + miniplaner.mypathstring + miniplaner.save5 +  lineSeparator + 
          "konnte nicht geöffnet werden oder nicht richtig eingelesen werden." + lineSeparator + 
          "Wahrscheinlich liegt ein Fehler in dieser Datei vor." + lineSeparator + 
          "Ändern Sie besser die Standardmessen nicht." + lineSeparator +  
          fehler.toString(),
          "Fehler",
      JOptionPane.INFORMATION_MESSAGE);
      return;
    }
  }


  /*========================================================================*/
  private void initFormMesse(String status)    {
  /*========================================================================*/
	JLabel lWoTag = new JLabel();
    JLabel lTag = new JLabel();
    JLabel labelListBox = new JLabel();
    JLabel lMonat = new JLabel();
    JLabel lWeitere = new JLabel();
    JLabel lUhrzeit = new JLabel();
    JLabel lMiniZahl = new JLabel();
    
    GridBagConstraints gbc;             /* Objekt für Layouteigenschaften   */
    
    JPanel panel = new JPanel();
    getContentPane().add(panel);
    panel.setBackground(Color.lightGray);
    panel.setLayout(new BorderLayout());    /* Layoutmanager "BorderLayout" */
    Point parloc = miniplaner.getLocation();
    setLocation(parloc.x + 30, parloc.y + 30);
     
    JPanel panel1 = new JPanel();
                                              /* Layoutmanager "FlowLayout" */    
    panel1.setLayout(new FlowLayout(FlowLayout.LEFT));
    JPanel panel2 = new JPanel();
                                /* Layout setzen und Komponenten hinzufügen */
    lUeberschrift.setFont(new Font(labelParameter.getSchriftart(), Font.BOLD, 
    		                      (labelParameter.getSchriftgroesse() * 3) / 2));

    lUeberschrift.setText(status);
    panel1.add(lUeberschrift);
                                          /* Layoutmanager "GridBagLayout" */
    GridBagLayout gbl2 = new GridBagLayout();
    panel2.setLayout(gbl2);
    labelListBox.setText("Folgende Standard-Messen existieren bereits:");
    gbc = setGbc(0, 0, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl2.setConstraints(labelListBox, gbc);
    panel2.add(labelListBox);

    listBox.setToolTipText("Liste der StandardMessen");
    gbc = setGbc(0, 1, 1,1);     /* Layouteigenschaften des Dialogelements */
    JScrollPane scrollListBox = new JScrollPane(listBox);
    gbl2.setConstraints(scrollListBox, gbc);
    panel2.add(scrollListBox);
 
    JPanel panel3 = new JPanel();
    GridBagLayout gbl3 = new GridBagLayout();
    panel3.setLayout(gbl3);         /* Layoutmanager "GridBagLayout" setzen */
    
    lWoTag.setText("Wochentag:");
    gbc = setGbc(0, 1, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(lWoTag, gbc);
    panel3.add(lWoTag);

    comboWoTag.setToolTipText("Wochentag");
    String [] comboWoTagString = new String[] {
                                                "egal", 
                                                "Montag", 
                                                "Dienstag", 
                                                "Mittwoch", 
                                                "Donnerstag", 
                                                "Freitag", 
                                                "Samstag", 
                                                "Sonntag"};
    for (int i = 0; i <comboWoTagString.length; ++i)
      comboWoTag.addItem(comboWoTagString[i]);
    gbc = setGbc(1, 1, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(comboWoTag, gbc);
    panel3.add(comboWoTag);

    lTag.setText("Tag des Monats:");
    gbc = setGbc(0, 2, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(lTag, gbc);
    panel3.add(lTag);

    comboTag.setToolTipText("Tag des Monats");
    String [] comboTagString = new String[] {
                                            "egal", 
                                            "1.", 
                                            "2.", 
                                            "3.", 
                                            "4.", 
                                            "5.", 
                                            "6.", 
                                            "7.", 
                                            "8.", 
                                            "9.", 
                                            "10.", 
                                            "11.", 
                                            "12.", 
                                            "13.", 
                                            "14.", 
                                            "15.", 
                                            "16.", 
                                            "17.", 
                                            "18.", 
                                            "19.", 
                                            "20.", 
                                            "21.", 
                                            "22.", 
                                            "23.", 
                                            "24.", 
                                            "25.", 
                                            "26.", 
                                            "27.", 
                                            "28.", 
                                            "29.", 
                                            "30.", 
                                            "31."};
    for (int i = 0; i < comboTagString.length; ++i)
        comboTag.addItem(comboTagString[i]);
    gbc = setGbc(1, 2, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(comboTag, gbc);
    panel3.add(comboTag);

    lMonat.setText("Monat:");
    gbc = setGbc(0, 3, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(lMonat, gbc);
    panel3.add(lMonat);

    comboMonat.setToolTipText("Monat");
    String [] comboMonatString = new String[] {
                                                "egal", 
                                                "Januar", 
                                                "Februar", 
                                                "März", 
                                                "April", 
                                                "Mai", 
                                                "Juni", 
                                                "Juli", 
                                                "August", 
                                                "September", 
                                                "Oktober", 
                                                "November", 
                                                "Dezember"};
    for (int i = 0; i < comboMonatString.length; ++i)
      comboMonat.addItem(comboMonatString[i]);
    gbc = setGbc(1, 3, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(comboMonat, gbc);
    panel3.add(comboMonat);

    lWeitere.setText("weitere Einschränkungen:");
    gbc = setGbc(0, 4, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(lWeitere, gbc);
    panel3.add(lWeitere);

    comboWeiteres.setToolTipText("weitere Einschränkungen");
    String [] comboWeiteresString = new String[] {
                                                     "keine", 
                                                     "1. im Monat", 
                                                     "2. im Monat", 
                                                     "3. im Monat", 
                                                     "4. im Monat", 
                                                     "letzter im Monat", 
                                                     "Aschermittwoch", 
                                                     "Gründonnerstag", 
                                                     "Karfreitag", 
                                                     "Ostern", 
                                                     "Christi Himmelfahrt", 
                                                     "Pfingsten", 
                                                     "Fronleichnam"};
    for (int i = 0; i < comboWeiteresString.length; ++i)
      comboWeiteres.addItem(comboWeiteresString[i]);
    gbc = setGbc(1, 4, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(comboWeiteres, gbc);
    panel3.add(comboWeiteres);

    lUhrzeit.setText("Uhrzeit:");
    gbc = setGbc(0, 5, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(lUhrzeit, gbc);
    panel3.add(lUhrzeit);

    eUhrzeit.setText("");
    eUhrzeit.setToolTipText("Uhrzeit in der Form hh:mm");
    gbc = setGbc(1, 5, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbc.ipadx = 50;                                  /* minimale Breite     */
    gbc.ipady = 5;                                   /* minimale Höhe       */
    gbl3.setConstraints(eUhrzeit, gbc);
    panel3.add(eUhrzeit);

    lMiniZahl.setText("Ministrantenzahl:");
    gbc = setGbc(0, 8, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(lMiniZahl, gbc);
    panel3.add(lMiniZahl);

    eMiniZahl.setText("");
    eMiniZahl.setToolTipText("Anzahl Ministranten und Ministranten für Weihrauch in der Form xx ww");
    gbc = setGbc(1, 8, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbc.ipadx = 50;                                  /* minimale Breite     */
    gbc.ipady = 5;                                   /* minimale Höhe       */
    gbl3.setConstraints(eMiniZahl, gbc);
    panel3.add(eMiniZahl);

    bOK.setText("OK");
    bOK.setToolTipText("OK (Aktion: Neu/Löschen durchführen)");
    bOK.addActionListener(this);
    gbc = setGbc(1, 9, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(bOK, gbc);
    panel3.add(bOK);
    
    JPanel panel4 = new JPanel();
                                              /* Layoutmanager "FlowLayout" */
    panel4.setLayout(new FlowLayout(FlowLayout.RIGHT, 50, 20));      
    bSchliessen.setText("Schließen");
    bSchliessen.setToolTipText("Fenster schließen");
    bSchliessen.addActionListener(this);
    panel4.add(bSchliessen);
    
    panel.add(panel1, BorderLayout.NORTH);
    panel.add(panel2, BorderLayout.WEST);
    
    JPanel panelc = new JPanel();
    JLabel lab = new JLabel();
    lab.setText("  ");
    panelc.add(lab);
    panel.add(panelc, BorderLayout.CENTER);
    
    panel.add(panel3, BorderLayout.EAST);
    panel.add(panel4, BorderLayout.SOUTH);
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
    if (cmd.equals("OK")) {
      bOK_click(source, event);
    }
    else if (cmd.equals("Schließen")) {
      setDialogResult(DialogResult.OK);
      endWindows();                                  /* Fenster schließen */
    }

  }
  
  
  /*========================================================================*/  
  public void itemStateChanged(ItemEvent event)   {
  /*========================================================================*/
    System.out.println("itemStateChanged");
    String sel = (String) event.getItem();
    System.out.println("  Combo Auswahl: " + sel);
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
}
