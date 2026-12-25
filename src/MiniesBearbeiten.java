/* MiniesBearbeiten.java */

import java.awt.*;
import java.awt.event.*;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import java.io.IOException;
  
/**
  */
/*--------------------------------------------------------------------------*/
public class MiniesBearbeiten extends JDialog 
                              implements ActionListener,
                                         ItemListener,
                                         ListSelectionListener,
                                         MouseListener { 
/*--------------------------------------------------------------------------*/ 
  private static final long serialVersionUID = 1L;
                              /** Kopie von allen Ministranten              */
  public Minie u_alle[] = new Minie[MinieSize.NUMBER_MINIES];
                              /** Anzahl Ministranten                       */
  public int u_menge = 0;
  public FeldInformationen u_felder[] = new FeldInformationen[MinieSize.NUMBER_MESSEN];
                                        /* Hauptklasse                      */
  private Miniplaner miniplaner = null;
                              /** Label-Object um Ansicht-Parameter zu holen*/
  private MessenMiniesLabel labelParameter = null;
  private int dialogResult;
                              /** Zeilenende                                */
  private String lineSeparator;
                                        /* Oberfläche Objekte               */
  private JPanel panel;                 /* Hauptpanel                       */
  private JLabel lnichtministr = new JLabel();
  private DefaultListModel liste = new DefaultListModel();
  private JList listBox = new JList(liste);
  private JTextField edit = new JTextField(20);
  private JTextField datum = new JTextField(10);
  private JLabel lStatus = new JLabel();
  private JButton bOK = new JButton();
  private JCheckBox checkWeih = new JCheckBox();
  private JTextField eMo = new JTextField(11);
  private JTextField eDi = new JTextField(11);
  private JTextField eMi = new JTextField(11);
  private JTextField eDo = new JTextField(11);
  private JTextField eFr = new JTextField(11);
  private JTextField eSa = new JTextField(11);
  private JTextField eSo = new JTextField(22);
    
  /*========================================================================*/    
  public MiniesBearbeiten(JFrame owner, String title)    {
  /*========================================================================*/
    super(owner, title, true);
    miniplaner = (Miniplaner)owner;
    lineSeparator = System.getProperty("line.separator");
  }
  
  /**
   * Dialog Start 
   */
  /*========================================================================*/
    public void startMiniesBearbeiten(Minie alle[],int menge,
                                      FeldInformationen felder[],
                                      String status)  {
  /*========================================================================*/
    labelParameter = miniplaner.getLabelParameter();
                                      /* Sicherheits try-catch ersetzt
                                       *  try catches in folgenden Methoden */    
    try  {
      initFormMinies(status);        
      UberGabe(alle, menge, felder);
      if (status.equals("Neu"))
        bNeu_click();
      else if (status.equals("Ändern"))
    	bAnders_click();
      else if (status.equals("Löschen"))
    	bLoschen_click();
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
    catch (Exception fehler)  {
      JOptionPane.showMessageDialog(this,
          "Dieses Fenster kann aufgrund eines Fehlers nicht angezeigt werden." + lineSeparator +
          fehler.toString(),
          "Fehler",
          JOptionPane.ERROR_MESSAGE);
      setDialogResult(DialogResult.CANCEL);
      endWindows();
    }
  }

  /**
   * MiniesBearbeiten überlädt dispose, damit es die Komponentenliste
   * bereinigen kann.
   */
  /*========================================================================*/
  private void endWindows()    {
  /*========================================================================*/
    setVisible(false);                               /* Fenster unsichtbar  */
    dispose();                               /* Windows Resources freigeben */ 
  }
    
  /**
   * Die Daten von normal in u_normal umformen
   */
  /*========================================================================*/
  private void UberGabe(Minie[] alle, int menge, FeldInformationen[] felder)    {
  /*========================================================================*/
    u_menge = menge;
    for (int x = 0; x < u_alle.length; x++)
      u_alle[x] = new Minie();
    for (int x = 0; x < u_menge ; x++ )    {
      u_alle[x].Name = alle[x].Name;
      u_alle[x].Geburtsdatum = alle[x].Geburtsdatum;
      u_alle[x].kannNicht = alle[x].kannNicht;
      u_alle[x].WeihFhk = alle[x].WeihFhk;
    }
    for (int x = 0; x < felder.length;x++)    {
      u_felder[x] = new FeldInformationen();
      u_felder[x].Messe = felder[x].Messe;
      for (int y = 0; y < felder[0].kannMinie.length; y++)    {
        u_felder[x].kannMinie[y] = felder[x].kannMinie[y];
        u_felder[x].Inf[y] = felder[x].Inf[y];
      }
    }
  }
  /*========================================================================*/
  private void bNeu_click()    {
  /*========================================================================*/
    try  {                                          /* Sicherheit try-catch */
      lStatus.setText("Neu");
      liste.clear();
      for (int x = 0; x < u_menge; x++)
        liste.addElement(u_alle[x].Name);
      
      listBox.setEnabled(false);    
      eMo.setEnabled(true);
      eMo.setText("");
      eDi.setEnabled(true);
      eDi.setText("");
      eMi.setEnabled(true);
      eMi.setText("");
      eDo.setEnabled(true);
      eDo.setText("");
      eFr.setEnabled(true);
      eFr.setText("");
      eSa.setEnabled(true);
      eSa.setText("");
      eSo.setEnabled(true);
      eSo.setText("");
            
      checkWeih.setEnabled(true);
      edit.setText("");
      edit.setEnabled(true);
      datum.setText("");
      datum.setEnabled(true);
      edit.setEnabled(true);
    }
    catch (Exception fehler)    {
      JOptionPane.showMessageDialog(this,
          "Kann nicht auf Neu umstellen."  + lineSeparator + 
          "Da ein schwerwiegender Fehler zugrund liegen muss, wird automatisch das Fenster geschlossen."  + lineSeparator +
          fehler.toString(), 
          "Fehler", 
          JOptionPane.ERROR_MESSAGE);
       
      setDialogResult(DialogResult.CANCEL);
      endWindows();
    }
  }
  
  /*========================================================================*/
  private void bAnders_click()    {
  /*========================================================================*/
    try {                                          /* Sicherheits try-catch */
      lStatus.setText("Ändern");
      liste.clear();
      for (int x = 0; x < u_menge; x++)
        liste.addElement(u_alle[x].Name);
      
      listBox.setEnabled(true);
      eMo.setEnabled(true);
      eMo.setText("");
      eDi.setEnabled(true);
      eDi.setText("");
      eMi.setEnabled(true);
      eMi.setText("");
      eDo.setEnabled(true);
      eDo.setText("");
      eFr.setEnabled(true);
      eFr.setText("");
      eSa.setEnabled(true);
      eSa.setText("");
      eSo.setEnabled(true);
      eSo.setText("");
            
      checkWeih.setEnabled(true);
      checkWeih.setSelected(false);
      edit.setText("");
      edit.setEnabled(false);
      datum.setText("");
      datum.setEnabled(true);
//      listBox.focus();
      listBox.setFocusable(true);
    }
    catch (Exception fehler)  {
      JOptionPane.showMessageDialog(this,
          "Kann nicht auf Ändern umstellen. " + lineSeparator + 
          "Da ein schwerwiegender Fehler zugrund liegen muss, wird automatisch das Fenster geschlossen."   + lineSeparator +
          fehler.toString(), 
          "Fehler", 
          JOptionPane.ERROR_MESSAGE);
       
      setDialogResult(DialogResult.CANCEL);
      endWindows();
    }
  }
  /*========================================================================*/
  private void bLoschen_click()    {
  /*========================================================================*/
    try  {                                         /* Sicherheits try-catch */
      lStatus.setText("Löschen");
      liste.clear();
      for (int x = 0; x < u_menge; x++)
        liste.addElement(u_alle[x].Name);
      
      listBox.setEnabled(true);
      eMo.setEnabled(false);
      eMo.setText("");
      eDi.setEnabled(false);
      eDi.setText("");
      eMi.setEnabled(false);
      eMi.setText("");
      eDo.setEnabled(false);
      eDo.setText("");
      eFr.setEnabled(false);
      eFr.setText("");
      eSa.setEnabled(false);
      eSa.setText("");
      eSo.setEnabled(false);
      eSo.setText("");
            
      checkWeih.setEnabled(false);
      checkWeih.setEnabled(false);
      edit.setText("");
      edit.setEnabled(false);
      datum.setText("");
      datum.setEnabled(false);
    }
    catch (Exception fehler) {
      JOptionPane.showMessageDialog(this,
          "Kann nicht auf Löschen umstellen. " + lineSeparator + 
          "Da ein schwerwiegender Fehler zugrund liegen muss, wird automatisch das Fenster geschlossen."   + lineSeparator +
          fehler.toString(), 
          "Fehler", 
          JOptionPane.ERROR_MESSAGE);
      setDialogResult(DialogResult.CANCEL);
      endWindows();
    }
  }
  /*========================================================================*/    
  private void listBox_selectedIndexChanged(Object source,
                                            ListSelectionEvent e)    {
  /*========================================================================*/
    try  {                                         /* Sicherheits try-catch */
      int etr = listBox.getSelectedIndex();
      edit.setText(u_alle[etr].Name);                /* Name Vorname        */
      edit.setEnabled(false);
      String dat = u_alle[etr].Geburtsdatum;       /* Geburtsdatum JJJJMMTT */
      dat = dat.substring(6, 8) + "." + dat.substring(4, 6) + "." + dat.substring(0, 4);
      datum.setText(dat);                        /* Geburtsdatum TT.MM.JJJJ */
      String zeitenSoMo[] = new String[7];
      for (int x = 0; x < zeitenSoMo.length; x++)
        zeitenSoMo[x] = "";
                                   /* rausfinden welche Einträge
                                    *  zum entsprechenden Wochentag gehören */
      for (int x = 0; x < u_alle[0].kannNicht.length; x++)    {
        if (u_alle[etr].kannNicht[x].getDate().equals(new MesseKalender(0)))
          break;
        else  {
          String min = "";
          if (u_alle[etr].kannNicht[x].getMinute() < 10)
            min = "0";
          min = min + u_alle[etr].kannNicht[x].getMinute();
          zeitenSoMo[u_alle[etr].kannNicht[x].getDayOfWeek()] = zeitenSoMo[u_alle[etr].kannNicht[x].getDayOfWeek()] + u_alle[etr].kannNicht[x].getHour() + ":" + min + ", ";
        }
      }
      eSo.setText(zeitenSoMo[0]);
      eMo.setText(zeitenSoMo[1]);
      eDi.setText(zeitenSoMo[2]);
      eMi.setText(zeitenSoMo[3]);
      eDo.setText(zeitenSoMo[4]);
      eFr.setText(zeitenSoMo[5]);
      eSa.setText(zeitenSoMo[6]);
            
      if (u_alle[etr].WeihFhk)
        checkWeih.setSelected(true);
      else
        checkWeih.setSelected(false);
    }
    catch (Exception fehler)    {
       JOptionPane.showMessageDialog(this,
          "Die Voreinstellung, wann dieser Mensch ministrieren kann funktioniert nicht. Überprüfen Sie bitte selbst." + lineSeparator +
          fehler.toString(), 
          "Fehler",
          JOptionPane.INFORMATION_MESSAGE);
    }
  }
  
  /*========================================================================*/    
  private void eingabePrufen(Object source)    {
  /*========================================================================*/
    try {              /* Sicherheits try-catch + NumberFormatException try */
      String testobj = ((JTextField) source).getText();
      for (int x = 0;;)    {
        if (!testobj.trim().equals("") && !testobj.trim().equals(","))    {
                                       /*Ist die Zeitangabe richtig lang 
                                        * und hat sie einen Doppelpunkt?    */
          int dopp = testobj.indexOf(":");
          if (dopp != 1 && dopp != 2)    {
            NumberFormatException fehler = new NumberFormatException();
            throw fehler;
          }
                                           /* kommen auch bloß Ziffern vor? */
          int test2 = Integer.valueOf(testobj.substring(0,dopp)).intValue();
          if (test2 < 0)    {
            NumberFormatException fehler = new NumberFormatException();
            throw fehler;
          }
                                             /* gleiche Spielchen mit Komma */
               /* hört die Angabe nach dieser zeit auf oder steht ein Komma?*/
          if ((testobj.length() < dopp +3) ||
              (testobj.indexOf(",") != dopp +3 && testobj.length() > dopp +3))    {
            NumberFormatException fehler = new NumberFormatException();
            throw fehler;
          }
                                      /* kommen auch hier bloß Ziffern vor? */
          test2 = Integer.valueOf(testobj.substring(dopp+1,dopp +3)).intValue();
          if (test2 < 0) {
            NumberFormatException fehler = new NumberFormatException();
            throw fehler;
          }
                       /* Dann müsste ja eine Formatierung in Zeit klappen? */
                       /* Fehlerursche hier zB zu große Zahlen              */
          MesseKalender t_test = new MesseKalender(2000,1,1,Integer.valueOf(testobj.substring(0,dopp)).intValue(),
                                                            Integer.valueOf(testobj.substring(dopp +1, dopp +3)).intValue());
          if (testobj.length() > dopp +4)
            testobj = testobj.substring(dopp +4).trim();
          else
            testobj = "";
        }
        else                                         /* keine Eingabe       */
          break;
      }
    }
    catch (NumberFormatException fehler)    {
      JOptionPane.showMessageDialog(this,
          "Die Uhrzeiteingabe muss in der Form \"hh:mm, hh:mm, hh:mm\" erfolgen, also z.B. \"4:15, 12:56\".",
          "Falsches Format der Eingabe",
          JOptionPane.INFORMATION_MESSAGE);
      ((JTextField) source).setText("");
    }
    catch (Exception fehler)    {
      JOptionPane.showMessageDialog(this,
          "Bei Ihrer Eingabe trat ein Fehler auf." + lineSeparator +
          fehler.toString() ,
          "Wahrscheinlich nicht so schlimm.",
          JOptionPane.INFORMATION_MESSAGE);
      ((JTextField) source).setText("");
    }
  }
  
   
  /*========================================================================*/    
  private void eingabeGeburtstagPrufen(Object source)    {
  /*========================================================================*/
    String testobj = null; 
    try {              /* Sicherheits try-catch + NumberFormatException try */
      testobj = ((JTextField) source).getText();
      testobj = testobj.trim();
      if (testobj.equals(""))
        return;
      if (testobj.length() >= 10)    {
                                            /* Ist der Geburtstag richtig lang 
                                             * und hat er zwei Punkten ?    */
        int punkt1 = testobj.indexOf(".");
        int punkt2 =  testobj.substring(punkt1 + 1).indexOf(".");
        if ((punkt1 != 2)      ||
            (punkt2 != 2)) {
          NumberFormatException fehler = new NumberFormatException();
          throw fehler;
        }
                                           /* kommen auch bloß Ziffern vor? */
        int tag = Integer.valueOf(testobj.substring(0, 2)).intValue();
        int monat = Integer.valueOf(testobj.substring(3, 5)).intValue();
        int jahr = Integer.valueOf(testobj.substring(6)).intValue();
        boolean pruf = checkDatum(tag, monat, jahr);         /* Datum prüfen        */
        if (pruf != true){
          NumberFormatException fehler = new NumberFormatException();
          throw fehler;
        }
      }
    }
    catch (NumberFormatException fehler)    {
      JOptionPane.showMessageDialog(this,
          "Die Geburtstageingabe muss in der Form \"TT.MM.JJJJ\" erfolgen, also z.B. \"01.01.1970\"" + lineSeparator +
          " statt\"" + testobj + "\"",
          "Falsches Format der Eingabe",
          JOptionPane.INFORMATION_MESSAGE);
      ((JTextField) source).setText("");
    }
    catch (Exception fehler)    {
      JOptionPane.showMessageDialog(this,
          "Bei Ihrer Eingabe trat ein Fehler auf." + lineSeparator +
          fehler.toString() ,
          "Wahrscheinlich nicht so schlimm.",
          JOptionPane.INFORMATION_MESSAGE);
      ((JTextField) source).setText("");
    }
  }
  /**
   *  übernimmt die vom Benutzer als String gemachten Angaben in ein MesseKalender-Array
   */
  
  /*========================================================================*/    
  private MesseKalender[] MinistrierZeitenUebernehmen()    {
  /*========================================================================*/    
    MesseKalender ubergabe[] = new MesseKalender[u_alle[0].kannNicht.length];
    MesseKalender ubergabe2[] = new MesseKalender[u_alle[0].kannNicht.length];
    int ubergabemenge = ubergabe.length;
    boolean weiterordnen = true;
        
    for (int x = 0; x < ubergabe.length; x++)    {
      ubergabe[x] = new MesseKalender(0);
      ubergabe2[x] = new MesseKalender(0);
    }
    
    try  {                                          /*Sicherheits try-catch */
            //Dieses Sub bläht sich so auf, da aus Rücksicht auf deen Editor kein Steuerelementefeld eSo-eMo gewählt wurde
                                                    /* Sonntagseintragungen */
      ubergabe = MZUHilfssub(eSo.getText(),0);
                          /* Die aktuelle Anzahl der Eintragungen ermitteln */
      for (int x = 0; x < ubergabe.length; x++)    {
        if (ubergabe[x].equals(new MesseKalender(0))) {
          ubergabemenge = x;
          break;
        }
       }
                                          /* Montag: erst zwischenspeichern */
      ubergabe2 = MZUHilfssub(eMo.getText(),1);
                                                     /* und dann übertragen */
      for (int x = 0; x < ubergabe.length; x++)    {
        if (ubergabe2[x].equals(new MesseKalender(0)))    {
          ubergabemenge = ubergabemenge + x;
          break;
        }
                                    /* Wenn im ersten Feld, wo überhaupt
                                     *  was vorkommt zehn Eintragungen sind */
        if (x == (MinieSize.NUMBER_MESSEN_KANNICHT - 1))    {
          ubergabemenge = MinieSize.NUMBER_MESSEN_KANNICHT;
          break;
        }
        if (x + ubergabemenge >= ubergabe.length)    {
          JOptionPane.showMessageDialog(this,
              "Es sind je Ministrant höchstens " + ubergabe.length + " Zeiten zulässig, an denen er nicht ministrieren kann." + lineSeparator + 
              "Alle weitere werden nicht übernommen.",
              "Überforderung", 
              JOptionPane.INFORMATION_MESSAGE);
          ubergabemenge = ubergabe.length;
          break;
        }
        ubergabe[x + ubergabemenge] = ubergabe2[x];
      }
                                        /* Dienstag: erst zwischenspeichern */
      ubergabe2 = MZUHilfssub(eDi.getText(),2);
      for (int x = 0; x < ubergabe.length; x++)    {
        if (ubergabe2[x].equals(new MesseKalender(0)))    {
          ubergabemenge = ubergabemenge + x;
          break;
        }
        if (x == (MinieSize.NUMBER_MESSEN_KANNICHT - 1)){
          ubergabemenge = MinieSize.NUMBER_MESSEN_KANNICHT;
          break;
        }
        if (x + ubergabemenge >= ubergabe.length)    {
          JOptionPane.showMessageDialog(this,
               "Es sind je Ministrant höchstens " + ubergabe.length + " Zeiten zulässig, an denen er nicht ministrieren kann." + lineSeparator + 
               "Alle weitere werden nicht übernommen.", 
               "Überforderung", 
               JOptionPane.INFORMATION_MESSAGE);
          ubergabemenge = ubergabe.length;
          break;
        }
        ubergabe[x + ubergabemenge] = ubergabe2[x];
      }
                                                     /* Mittwoch            */
      ubergabe2 = MZUHilfssub(eMi.getText(),3);
      for (int x = 0; x < ubergabe.length; x++)    {
        if (ubergabe2[x].equals(new MesseKalender(0)))    {
          ubergabemenge = ubergabemenge + x;
          break;
        }
        if (x == (MinieSize.NUMBER_MESSEN_KANNICHT - 1)) {
          ubergabemenge = MinieSize.NUMBER_MESSEN_KANNICHT;
          break;
        }
        if (x + ubergabemenge >= ubergabe.length)    {
          JOptionPane.showMessageDialog(this,
              "Es sind je Ministrant höchstens " + ubergabe.length + " Zeiten zulässig, an denen er nicht ministrieren kann." + lineSeparator + 
              "Alle weitere werden nicht übernommen.", 
              "Überforderung", 
              JOptionPane.INFORMATION_MESSAGE);
          ubergabemenge = ubergabe.length;
          break;
        }
        ubergabe[x + ubergabemenge] = ubergabe2[x];
      }
                                                     /* Donnerstag          */
      ubergabe2 = MZUHilfssub(eDo.getText(),4);
      for (int x = 0; x < ubergabe.length; x++)        {
        if (ubergabe2[x].equals(new MesseKalender(0)))    {
          ubergabemenge = ubergabemenge + x;
          break;
        }
        if (x == (MinieSize.NUMBER_MESSEN_KANNICHT - 1))        {
          ubergabemenge = MinieSize.NUMBER_MESSEN_KANNICHT;
          break;
        }
        if (x + ubergabemenge >= ubergabe.length)    {
          JOptionPane.showMessageDialog(this,
              "Es sind je Ministrant höchstens " + ubergabe.length + " Zeiten zulässig, an denen er nicht ministrieren kann." + lineSeparator + "" +
              "Alle weitere werden nicht übernommen.", 
              "Überforderung", 
              JOptionPane.INFORMATION_MESSAGE);
          ubergabemenge = ubergabe.length;
          break;
        }
        ubergabe[x + ubergabemenge] = ubergabe2[x];
      }
                                                     /* Freitag             */
      ubergabe2 = MZUHilfssub(eFr.getText(),5);
      for (int x = 0; x < ubergabe.length; x++)    {
        if (ubergabe2[x].equals(new MesseKalender(0)))    {
          ubergabemenge = ubergabemenge + x;
          break;
        }
        if (x == (MinieSize.NUMBER_MESSEN_KANNICHT - 1))    {
          ubergabemenge = MinieSize.NUMBER_MESSEN_KANNICHT;
          break;
        }
        if (x + ubergabemenge >= ubergabe.length)     {
          JOptionPane.showMessageDialog(this,
              "Es sind je Ministrant höchstens " + ubergabe.length + " Zeiten zulässig, an denen er nicht ministrieren kann." + lineSeparator + 
              "Alle weitere werden nicht übernommen.", 
              "Überforderung", 
              JOptionPane.INFORMATION_MESSAGE);
          ubergabemenge = ubergabe.length;
          break;
        }
        ubergabe[x + ubergabemenge] = ubergabe2[x];
      }
                                                     /* Samstag             */
      ubergabe2 = MZUHilfssub(eSa.getText(),6);
      for (int x = 0; x < ubergabe.length; x++)    {
        if (ubergabe2[x].equals(new MesseKalender(0)))    {
          ubergabemenge = ubergabemenge + x;
          break;
        }
        if (x == (MinieSize.NUMBER_MESSEN_KANNICHT - 1))    {
          ubergabemenge = MinieSize.NUMBER_MESSEN_KANNICHT;
          break;
        }
        if (x + ubergabemenge >= ubergabe.length)    {
          JOptionPane.showMessageDialog(this,
              "Es sind je Ministrant höchstens " + ubergabe.length + " Zeiten zulässig, an denen er nicht ministrieren kann." + lineSeparator + 
              "Alle weitere werden nicht übernommen.", 
              "Überforderung", 
              JOptionPane.INFORMATION_MESSAGE);
          ubergabemenge = ubergabe.length;
          break;
        }
        ubergabe[x + ubergabemenge] = ubergabe2[x];
      }
                                        /* Die Eintragungen nach Datum ordnen
                                         * (Bubble-Sort, frei Hand)          */
      for (int x = 0; weiterordnen; x++)  {
        weiterordnen = false;
                   /* -x, da letzter Wert nach 1.tem Durchlauf sicher stimmt */
        for (int y = 0; y < ubergabe.length  -1 -x; y++)    {
                                  /* leere Zeiten nicht nach vorne sortiern */
          if (ubergabe[y+1].equals(new MesseKalender(0)))
            break;
                                                    /* umdrehen falls nötig */
          if (ubergabe[y].compareTo(ubergabe[y+1]) == 1)    {
            ubergabe2[0] = ubergabe[y];
            ubergabe[y] = ubergabe[y+1];
            ubergabe[y+1] = ubergabe2[0];
                               /* erst raus, wenn einmal alles geordnet war */
            weiterordnen = true;
          }
        }
      }
      return(ubergabe);
    }
    catch (Exception fehler) {
      JOptionPane.showMessageDialog(this,
          "Die Zeiten konnten aufgrund eines Fehlers nicht übernommen werden." + 
          fehler.toString(),
          "Fehler",
          JOptionPane.INFORMATION_MESSAGE);
      for (int x = 0; x < ubergabe.length; x++)
        ubergabe[x] = new MesseKalender(0);
      return(ubergabe);
    }
  }
  
  /**
   * @param ganzeEingabe
   * @param wotag = 0: Sonntag, wotag = 6:Samstag
   * @return
   * Dieses Hilfssub hat keine eigene Fehlerbehandlung,
   *  sie geht im einzigen Aufrufer, MinistrierZeitenUebernehmen auf
   */
  /*========================================================================*/    
  private MesseKalender[] MZUHilfssub(String ganzeEingabe, int wotag)    {
  /*========================================================================*/
    MesseKalender zwubergabe[] = new MesseKalender[u_alle[0].kannNicht.length];
    int unr = -1;
    int dopp;
    String einzeln;
        
    for (int x = 0; x < zwubergabe.length; x++)
      zwubergabe[x] = new MesseKalender(0);
                 /*zunächst müssen die Eingaben umgewandelt werden in Daten */
    for (;;) {
      if (!ganzeEingabe.trim().equals(""))    {
                                  /* gibt es nur einen Eintrag,
                                   *  ganzeEingabe entsprechend verkleinern */
        if (ganzeEingabe.indexOf(",") == -1){
          einzeln = ganzeEingabe;
          ganzeEingabe = "";
        }
        else  {
          einzeln = ganzeEingabe.substring(0,ganzeEingabe.indexOf(","));
          ganzeEingabe = ganzeEingabe.substring(ganzeEingabe.indexOf(",") +1).trim();
        }
                                      /* Testen, ob nicht zu viele Eingaben */
        if (unr < zwubergabe.length -1)
          unr++;
        else  {
          JOptionPane.showMessageDialog(this,
              "So viele Zeiten, zu denen nicht ministriert werden kann, kann dieses Programm nicht ertragen.",
              "Overload",
              JOptionPane.INFORMATION_MESSAGE);
          setDialogResult(DialogResult.CANCEL);
          endWindows();
          break;                                     /* raus aus for        */
        }
                                                     /* Übernehmen der Zeit */
        dopp = einzeln.indexOf(":");
                                            /* Der 2.1.2000 war ein Sonntag */
        zwubergabe[unr] = new MesseKalender(2000,1,2 + wotag,Integer.valueOf(einzeln.substring(0,dopp)).intValue(),
                                                   Integer.valueOf(einzeln.substring(dopp +1, dopp +3)).intValue());                
      }
    else                                /* alles in diesem Feld ausgewertet */
      break;
    }
    return(zwubergabe);
  }
  
  /**
   *  liefert als <code>String</code> den eingegebenen Geburtstag
   */
  
  /*========================================================================*/    
  private String geburtstagUebernehmen()    {
  /*========================================================================*/
    String ret = null;
    String sTag = null;
    String sMonat = null;
    String sJahr = null;
    String eingabe = new String ("");
    boolean pruf = true;
    
    eingabe = datum.getText();
    try {
      if ((eingabe == null)         ||
          (eingabe.length() != 10))
        pruf = false;                                /* Fehler aufgetreten  */

      if (pruf == true) {
        int punkt1 = eingabe.indexOf(".");
        if (punkt1 != 2)
          pruf = false;                              /* Fehler aufgetreten  */
        else
          sTag = eingabe.substring(0, 2);            /* Tag                 */
      }
      if (pruf == true) {
        sMonat = eingabe.substring(3);
        int punkt2 = sMonat.indexOf(".");
        if (punkt2 != 2)
          pruf = false;                              /* Fehler aufgetreten  */
        else {
          sMonat = sMonat.substring(0, 2);           /* Monat               */
          sJahr = eingabe.substring(6, 10);          /* Jahr                */
        }
      }
      if (pruf == true) {
        int tag = Integer.valueOf(sTag).intValue();
        int monat = Integer.valueOf(sMonat).intValue();
        int jahr = Integer.valueOf(sJahr).intValue();
        pruf = checkDatum(tag, monat, jahr);         /* Datum prüfen        */
      }

      if (pruf != true){
        JOptionPane.showMessageDialog(this,
            "Die Geburtstageingabe muss in der Form \"TT.MM.JJJJ\" erfolgen, also z.B. \"01.01.1970\"",
            "Falsche Eingabe",
            JOptionPane.INFORMATION_MESSAGE);
        datum.setText("01.01.1970"); 
      }
    }
    catch (Exception fehler)    {
      JOptionPane.showMessageDialog(this,
          "Die Geburtstageingabe muss in der Form \"TT.MM.JJJJ\" erfolgen, also z.B. \"01.01.1970\"" + lineSeparator +
          "Fehler : " + lineSeparator+
          fehler.toString(),
          "Falsche Eingabe",
          JOptionPane.INFORMATION_MESSAGE);
      datum.setText("01.01.1970");
      pruf = false;                                  /* Fehler aufgetreten  */
    }
    if (pruf == true)
      ret = sJahr + sMonat + sTag;
    else
      ret = null;                                    /* falsche Eingabe     */

    return (ret);
  }
 /**
   *  liefert als <code>String</code> den eingegebenen Geburtstag
   */
  
  /*========================================================================*/    
  private boolean checkDatum(int tag, int monat, int jahr)    {
  /*========================================================================*/
    boolean ret = true;
    MesseKalender jetzt = new MesseKalender();       /* aktuelles Datum     */
    int aktJahr = jetzt.getYear();
    if ((tag >= 1)      &&                           /* Tag                 */
      (tag <= 31)       &&
      (monat >= 1)      &&                           /* Monat               */
      (monat <= 12)     &&
      (jahr >= 1970)    &&                           /* Jahr                */
      (jahr < aktJahr)) {
                                                     /* kein Fehler         */
    }
    else 
      ret = false;                                  /* Fehler aufgetreten  */
    if (ret == true) {
      if ((tag < 31)        ||
          (tag == 31)     &&
          (monat == 1)  ||
          (monat == 3)  ||
          (monat == 5)  ||
          (monat == 7)  ||
          (monat == 8)  ||
          (monat == 10) ||
          (monat == 12)) {
                                                     /* kein Fehler         */
      }
      else
        ret = false;                                 /* Fehler aufgetreten  */
    }
    if (ret == true) {
      if ((monat == 2)   &&
          (tag > 29))
        ret = false;                                /* Fehler aufgetreten  */    
    }
    if (ret == true) {
      if ((monat == 2)     &&
          (tag == 29)      &&
         ((jahr % 4) != 0))
        ret = false;                                 /* Fehler aufgetreten  */    
      }

    
    return (ret);
  }
  /*========================================================================*/
  private void bOK_click(Object source, ActionEvent e)    {
  /*========================================================================*/
    try  {                           /*Sicherheits try-catch ohne Einrücken */
      if (lStatus.getText().equals("Neu")) {
        if (edit.getText().equals(""))
          JOptionPane.showMessageDialog(this,
              "Na wie heißt er denn der neue Minie, ha??" + lineSeparator +
              "Wie soll denn ein Mini ohne Name erstellt werden?",
              "Ausnahmsweise Fehler vom Benutzer (von Dir!)",
              JOptionPane.INFORMATION_MESSAGE);
        else if (edit.getText().indexOf("<") != -1 || edit.getText().indexOf(">") != -1)
          JOptionPane.showMessageDialog(this,
              "Sorry, die Zeichen < und > sind nicht genehmigt." + lineSeparator + "Bitte um einen Namen ohne diese Zeichen",
              "Wirklich nötig?",
              JOptionPane.INFORMATION_MESSAGE);
        else if ((edit.getText().indexOf(" ") == -1 )                          ||
                (edit.getText().indexOf(" ") > (edit.getText().length() - 4)))
          JOptionPane.showMessageDialog(this,
              "Sorry, Name Vorname müssen mit Zwischenraum getrennt eingegeben werden ." + lineSeparator +
              "Bitte richtig eingeben",
              "Wirklich nötig?",
              JOptionPane.INFORMATION_MESSAGE);
        else if (u_menge >= u_alle.length)
          JOptionPane.showMessageDialog(this,
              "Mehr als " + u_alle.length + " Ministranten sind sehr viel für eine Gemeinde und zu viel für dieses schöne Programm",
              "Overload",
              JOptionPane.INFORMATION_MESSAGE);
        else  {                                      /* Name vorhanden      */
          String geburt = geburtstagUebernehmen();
          if (geburt == null)                        /* GeburtsDatum falsch */
        	return;
          Minie kurz = new Minie();
          int nr = 0;
                                       /* kurz kriegt die angegebenen Daten */
          kurz.Name = edit.getText();
          kurz.Geburtsdatum = geburt;
          if (checkWeih.isSelected())
            kurz.WeihFhk = true;
          else
            kurz.WeihFhk = false;
          kurz.kannNicht = MinistrierZeitenUebernehmen();
          boolean alt = miniplaner.getAlterOn(); /* sortiert nach Alter */

          for (int x = 0; x < u_menge; x++)    {
            if (alt == false) {                 /* Stelle im Alphabet finden */
              if (kurz.Name.toUpperCase().compareTo(u_alle[x].Name.toUpperCase()) < 0)    {
                nr = x;
                break;
              }
            }
            else {                                   /* sortiert nach Alter */
              int mini1 = Integer.valueOf(kurz.Geburtsdatum).intValue();
              int mini2 = Integer.valueOf(u_alle[x].Geburtsdatum).intValue();
              if (mini2 > mini1)    {             /* mini2 jünger als mini1 */
                nr = x;
                break;
              }    
            }
            if (x == u_menge - 1)    {
              nr = x + 1;
              break;
            }
          }
                                                     /* Dort einfügen       */
          u_menge++;
          for (int x = u_menge; x > nr ; x--)
            u_alle[x] = u_alle[x -1];
          u_alle[nr] = kurz;
          
          SpeichernMinies();                         /* Minis speichern     */
                                              /* Zeile in u_felder einfügen */
          for (int y = u_menge; y > nr; y--)
            for (int x = 0; x < u_felder.length; x++) {
              if (u_felder[x].Messe.equals(new MesseKalender(0)))
                break;
              u_felder[x].kannMinie[y] = u_felder[x].kannMinie[y -1];
              u_felder[x].Inf[y] = u_felder[x].Inf[y - 1];
            }
                                      /* Neue Eintragungen u_felder einbauen*/
                                      /* Achtung: Kopie befindet sich 
                                       * in Ministranten/openFileDialog     */
          for (int x = 0; x < u_felder.length; x++)    {
            if (u_felder[x].Messe.equals(new MesseKalender(0)))
              break;
            u_felder[x].kannMinie[nr] = true;
          }
          
          for (int x = 0; x < u_felder.length; x++)    {
            if (u_felder[x].Messe.equals(new MesseKalender(0)))
              break;
            for (int y = 0; y < u_alle[0].kannNicht.length; y ++)    {
              if (u_alle[nr].kannNicht[y].equals(new MesseKalender(0)))
                break;
              if (u_alle[nr].kannNicht[y].getDayOfWeek() == u_felder[x].Messe.getDayOfWeek() &&
                  u_alle[nr].kannNicht[y].getHour() == u_felder[x].Messe.getHour()           &&
                  u_alle[nr].kannNicht[y].getMinute() == u_felder[x].Messe.getMinute())    {
                u_felder[x].kannMinie[nr] = false;
                break;
              }
            }
          }
          bNeu_click();
        }                                            /* Ende Name vorhanden */
      }                                              /* Ende Status "Neu"   */
                                             /* Es sollen Einstellungen zu
                                              * einem Minie geändert werden */
      else if (lStatus.getText().equals("Ändern"))    {
        if (listBox.getSelectedIndex() == -1)
          JOptionPane.showMessageDialog(this,
              "Ja wer denn? Da müssens scho erst wen selektiern, dessen Zeiten anders gmacht werden solln.",
              "Erwartet aktivierten Eintrag im Listenfeld",
              JOptionPane.INFORMATION_MESSAGE);
        else {
          String geburt = geburtstagUebernehmen();
          if (geburt == null)                        /* GeburtsDatum falsch */
        	return;
          Minie kurz = new Minie();
          kurz.Name = listBox.getSelectedValue().toString();
          kurz.Geburtsdatum = geburt;
          if (checkWeih.isSelected())
            kurz.WeihFhk = true;
          else
            kurz.WeihFhk = false;
            
          kurz.kannNicht = MinistrierZeitenUebernehmen();
          boolean alt = miniplaner.getAlterOn(); /* sortiert nach Alter */
          String hilfdatum = u_alle[listBox.getSelectedIndex()].Geburtsdatum;
          u_alle[listBox.getSelectedIndex()] = kurz;
          if (alt){                                /* sortiert nach Alter */
            if (!hilfdatum.equals(kurz.Geburtsdatum)) {
              boolean sort = miniplaner.sortAlter(u_alle, u_menge);
              if (sort == false) {
                JOptionPane.showMessageDialog(this,
                    "Fehler bei der Vorbereitung der Speicherung der Eingabe" + lineSeparator +
                    "Sortierung nach Alter fehlerhaft",
                    "Großes Problem",
                    JOptionPane.INFORMATION_MESSAGE);
                return;
              } 
            }
          }
          SpeichernMinies();
             bAnders_click();
        }
      }
                                           /* Ein Mini soll gelöscht werden */
      else if (lStatus.getText().equals("Löschen"))    {
        if (listBox.getSelectedIndex() == -1)
          JOptionPane.showMessageDialog(this,
              "Ja wer denn? Da müssens scho erst wen selektiern, der eliminiert werdn soll.",
              "Erwartet aktivierten Eintrag im Listenfeld",
              JOptionPane.INFORMATION_MESSAGE);
        else  {
          int yes =    JOptionPane.showConfirmDialog(this,
                        "Soll " + listBox.getSelectedValue() + " wirklich gelöscht werden?",
                        "Meist nervige Sicherheitsabfrag",
                        JOptionPane.YES_NO_OPTION);
          if (yes == DialogResult.NO)    {
            bLoschen_click();
          }
          else if (yes == DialogResult.YES)    {
                                                     /* Mini löschen        */
            for (int x = listBox.getSelectedIndex(); x < u_menge - 1; x++)
              u_alle[x] = u_alle[x + 1];
            u_menge--;
            SpeichernMinies();
                                               /* Zeile in u_felder löschen */
            for (int y = listBox.getSelectedIndex(); y < u_menge; y++)
            for (int x = 0; x < u_felder.length; x++)    {
              if (u_felder[x].Messe.equals(new MesseKalender(0)))
                break;
              u_felder[x].kannMinie[y] = u_felder[x].kannMinie[y + 1];
              u_felder[x].Inf[y] = u_felder[x].Inf[y + 1];
            }
            
            for (int x = 0; x < u_felder.length; x++)    {
              if (u_felder[x].Messe.equals(new MesseKalender(0)))
                break;
              u_felder[x].kannMinie[u_menge] = false;
              u_felder[x].Inf[u_menge] = FeldInformationen.MINISTRIEREN_POSSIBLE;
            }
          }
        }
        bLoschen_click();
      }
    }
    catch (Exception fehler)    {
      JOptionPane.showMessageDialog(this,
          "Dank Auftreten eines Fehlers ist es ist nicht bekannt,"+ lineSeparator + 
          "inwiefern, das was angezeigt wird mit dem, was sich im Speicher befindet übereinstimmt." + lineSeparator + 
          "Es wird stark davon abgeraten vor dem Neustart dieses Programms einen Miniplan zu erstellen," + lineSeparator + 
          "da u.U. Zeilen den falschen Ministranten zugeordnet werden."+ lineSeparator + 
          "Beenden des Programms wird empfohlen."+ lineSeparator +
          "Fehler:" + lineSeparator +
          fehler.toString(),
          "Fehler",
          JOptionPane.ERROR_MESSAGE);
    }
  }
  
  /*========================================================================*/    
  private void SpeichernMinies()    {
  /*========================================================================*/
    String datenkette = new String();
    Minie minisalle[] = new Minie[u_menge];
    try  {                                         /* Sicherheits try-catch */
                                          /* Anzahl Ministranten übernehmen */
      for (int i = 0; i < minisalle.length; i++)
        minisalle[i] = u_alle[i];
      
      boolean alt = miniplaner.getAlterOn();       /* sortiert nach alter */
      if (alt == true) {               /* Ministranten nach Alphabet ordnen */
        boolean sort = miniplaner.sortAlphabet(minisalle, u_menge);
        if (sort == false) {
          JOptionPane.showMessageDialog(this,
          "Fehler bei der Vorbereitung der Speicherung der Datei " + miniplaner.mypathstring + miniplaner.save + lineSeparator +
          "Sortierung nach Alphabet fehlerhaft",
          "Großes Problem",
          JOptionPane.INFORMATION_MESSAGE);
          return;
        }
      }
 
                                     /* Umwandeln in abspeicherbares Format */
      for (int x = 0; x < u_menge; x++)    {
        String datenminie = miniplaner.createMinistrantXml(minisalle[x]); 
        datenkette = datenkette + datenminie;
      }
      
      try        {                         /* auf Datei "Minies.txt" schreiben */
        Utf8TextFiles.write(miniplaner.mypathstring + miniplaner.save, datenkette);
      }    
      catch (IOException fehler)    {
        JOptionPane.showMessageDialog(this,
            "Fehler beim Speichern der Datei " + miniplaner.mypathstring + miniplaner.save + lineSeparator +
            fehler.toString(),
            "Großes Problem",
            JOptionPane.INFORMATION_MESSAGE);
      }
    }
    catch (Exception fehler)    {
      JOptionPane.showMessageDialog(this,
          "Die Datei " + miniplaner.mypathstring + miniplaner.save + " konnte nicht richtig gespeichert werden." + lineSeparator + 
          " Überprüfen Sie ggf. selbst, ob diese Datei überhaupt existiert und, ob sie bis zum letzten Namen geht (Öffnen mit dem Editor)." + lineSeparator + 
          "Ist dies der Fall, so schließen Sie besser dieses Fenster (Minis Bearbeiten)." + lineSeparator + 
          "Andernfalls versuchen Sie diejenige Einstellung, die Sie gerade gemacht haben, wieder rückgängig zu machen und hoffen," + lineSeparator + 
          "dass dann wieder korrekt abgespeichert wird." + lineSeparator +
          fehler.toString(),
          "Fehler",
          JOptionPane.INFORMATION_MESSAGE);
    }
  }



  /*========================================================================*/
  private void initFormMinies(String status)    {
  /*========================================================================*/
    GridBagConstraints gbc;             /* Objekt für Layouteigenschaften   */
    JLabel lEdit = new JLabel();
    JLabel lDatum = new JLabel();
    JLabel lMi = new JLabel();
    JLabel lDi = new JLabel();
    JLabel lMo = new JLabel();
    JLabel lFr = new JLabel();
    JLabel lDo = new JLabel();
    JLabel lSa = new JLabel();
    JLabel lSo = new JLabel();
    panel = new JPanel();
    
    getContentPane().add(panel);
    panel.setBackground(Color.lightGray);
    panel.setLayout(new BorderLayout());    /* Layoutmanager "BorderLayout" */
    Point parloc = miniplaner.getLocation();
    setLocation(parloc.x + 30, parloc.y + 30);
    
    JPanel panel1 = new JPanel();
                                              /* Layoutmanager "FlowLayout" */    
    panel1.setLayout(new FlowLayout(FlowLayout.LEFT));
    JPanel panel2 = new JPanel();
    
    lStatus.setFont(new Font(labelParameter.getSchriftart(), Font.BOLD,
    		                (labelParameter.getSchriftgroesse() * 3) / 2));
    lStatus.setText(status);
    panel1.add(lStatus);
                                           /* Layoutmanager "GridBagLayout" */
    GridBagLayout gbl2 = new GridBagLayout();
    panel2.setLayout(gbl2);
       
    listBox.setEnabled(false);

    listBox.addListSelectionListener(this);
    gbc = setGbc(0, 0, 2, 2);     /* Layouteigenschaften des Dialogelements */
    gbl2.setConstraints(listBox, gbc);
    panel2.add(new JScrollPane(listBox));
//    panel.add(new JScrollPane(listBox));
    
    lEdit.setText("Ministrantenname");
    gbc = setGbc(0, 1, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl2.setConstraints(lEdit, gbc);
    panel2.add(lEdit);

    edit.setText("");
    edit.setToolTipText("Name Vorname");
    gbc = setGbc(0, 2, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl2.setConstraints(edit, gbc);
    panel2.add(edit);
    
    lDatum.setText("Geburtstag in der Form TT.MM.JJJJ");
    gbc = setGbc(0, 3, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl2.setConstraints(lDatum, gbc);
    panel2.add(lDatum);


    datum.setText("");
    datum.setToolTipText("Geburtstag in der Form TT.MM.JJJJ");
    datum.addMouseListener(this);
    gbc = setGbc(0, 4, 1, 1);    
    gbl2.setConstraints(datum, gbc);
    panel2.add(datum);
   
    JPanel panel3 = new JPanel();
    GridBagLayout gbl3 = new GridBagLayout();
    panel3.setLayout(gbl3);         /* Layoutmanager "GridBagLayout" setzen */

    lnichtministr.setText("Zu folgenden Zeiten kann dieser nicht ministrieren:");
    gbc = setGbc(1, 0, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(lnichtministr, gbc);
    panel3.add(lnichtministr);

    lMo.setText("Mo.");
    gbc = setGbc(0, 1, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(lMo, gbc);
    panel3.add(lMo);

    eMo.setText("");
    eMo.setToolTipText("Montagsmesse in der Form hh:mm (oder hh:mm,hh:mm,..)");
    eMo.addMouseListener(this);
    gbc = setGbc(1, 1, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(eMo, gbc);
    panel3.add(eMo);
    
    lMi.setText("Mi.");
    gbc = setGbc(0, 2, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(lMi, gbc);
    panel3.add(lMi);

    eMi.setText("");
    eMi.setToolTipText("Mittwochsmesse in der Form hh:mm (oder hh:mm,hh:mm,..)");
    eMi.addMouseListener(this);
    gbc = setGbc(1, 2, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(eMi, gbc);
    panel3.add(eMi);
    
    lFr.setText("Fr.");
    gbc = setGbc(0, 3, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(lFr, gbc);
    panel3.add(lFr);
    
    eFr.setText("");
    eFr.setToolTipText("Freitagsmesse in der Form hh:mm (oder hh:mm,hh:mm,..)");
    eFr.addMouseListener(this);
    gbc = setGbc(1, 3, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(eFr, gbc);
    panel3.add(eFr);
    
    lSo.setText("So.");
    gbc = setGbc(0, 4, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(lSo, gbc);
    panel3.add(lSo);
    
    eSo.setText("");
    eSo.setToolTipText("Sonntagsmesse in der Form hh:mm (oder hh:mm,hh:mm,..)");
    eSo.addMouseListener(this);
    gbc = setGbc(1, 4, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(eSo, gbc);
    panel3.add(eSo);

    checkWeih.setText("weihrauchfähig");
    gbc = setGbc(1, 5, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(checkWeih, gbc);
    panel3.add(checkWeih);

    lDi.setText("Di.");
    gbc = setGbc(2, 1, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(lDi, gbc);
    panel3.add(lDi);

    eDi.setText("");
    eDi.setToolTipText("Dienstagsmesse in der Form hh:mm (oder hh:mm,hh:mm,..)");
    eDi.addMouseListener(this);
    gbc = setGbc(3, 1, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(eDi, gbc);
    panel3.add(eDi);
 
    lDo.setText("Do.");
    gbc = setGbc(2, 2, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(lDo, gbc);
    panel3.add(lDo);

    eDo.setText("");
    eDo.setToolTipText("Donnerstagsmesse in der Form hh:mm (oder hh:mm,hh:mm,..)");
    eDo.addMouseListener(this);
    gbc = setGbc(3, 2, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(eDo, gbc);
    panel3.add(eDo);

    lSa.setText("Sa.");
    gbc = setGbc(2, 3, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(lSa, gbc);
    panel3.add(lSa);

    eSa.setText("");
    eSa.setToolTipText("Samtagsmesse in der Form hh:mm (oder hh:mm,hh:mm,..)");
    eSa.addMouseListener(this);
    gbc = setGbc(3, 3, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(eSa, gbc);
    panel3.add(eSa);
    
    bOK.setText("OK");
    bOK.setToolTipText("Aktion: Neu/Ändern/Löschen übernehmen");
    bOK.addActionListener(this);
    gbc = setGbc(3, 5, 1, 1);     /* Layouteigenschaften des Dialogelements */
    gbl3.setConstraints(bOK, gbc);
    panel3.add(bOK);
    
    JPanel panel4 = new JPanel();
                                              /* Layoutmanager "FlowLayout" */
    panel4.setLayout(new FlowLayout(FlowLayout.RIGHT, 38, 20));
    JButton bSchliessen = new JButton();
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
                    /* logische Spalte des linken Rands des Dialogelements  */
     gbc.gridx = x;
                    /* logische Zeile des oberen Rands des Dialogelements   */
     gbc.gridy = y;
                    /* horizontale Ausdehnung (in Zellen) des Dialogelements*/
     gbc.gridwidth = width;
                    /* verticale Ausdehnung (in Zellen) des Dialogelements  */
     gbc.gridheight = height;
     gbc.insets = new Insets(2, 2, 2, 2);            /* Rand setzen         */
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
      endWindows();                                    /* Fenster schließen */
    }

  }
  
  /*========================================================================*/  
  public void itemStateChanged(ItemEvent event)   {
  /*========================================================================*/
    System.out.println("itemStateChanged");
    String sel = (String) event.getItem();
    System.out.println("  Liste Auswahl: " + sel);
  }
  
   /**
   * Editfield Mouse-Bewegung
   * @Override
   */
  /*========================================================================*/
  public void mouseClicked(MouseEvent event) {
  /*========================================================================*/
  }
  /**
   * @Override
   */
  /*========================================================================*/
  public void mouseEntered(MouseEvent event) {
  /*========================================================================*/
  }
  /**
   * @Override
   */
  /*========================================================================*/
  public void mouseExited(MouseEvent event) {
  /*========================================================================*/
    Object source = event.getSource();
//    int ev = event.getID();
//    System.out.println(" mouseClicked Nr.: "  + ev + " Event: " + event.toString());
     if ((source.equals(eMo))  ||
         (source.equals(eDi))  ||
         (source.equals(eMi))  ||
         (source.equals(eDo))  ||
         (source.equals(eFr))  ||
         (source.equals(eSa))  ||
         (source.equals(eSo))) {
      eingabePrufen(source);   
    }
     if (source.equals(datum))
       eingabeGeburtstagPrufen(source);
  }
  /**
   * @Override
   */
  /*========================================================================*/
  public void mousePressed(MouseEvent event) {
  /*========================================================================*/
  }
  /**
   * @Override
   */
  /*========================================================================*/
  public void mouseReleased(MouseEvent event) {
  /*========================================================================*/
  }
  /**
   * @Override
   */
  /*========================================================================*/
  public void valueChanged(ListSelectionEvent event) {
  /*========================================================================*/
//    listBox.addOnSelectedIndexChanged(new EventHandler(this.listBox_selectedIndexChanged));
    Object source = event.getSource();
//    System.out.println(" listBox : valueChanged" + event.toString());
    if (source.equals(listBox)) {
      int etr = listBox.getSelectedIndex();
      if ((etr >= 0)            &&
          (etr < u_alle.length))
        listBox_selectedIndexChanged(source, event);
    }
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
