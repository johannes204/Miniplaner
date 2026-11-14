/* StandardMesse.java */

import java.awt.*;

/**
 * StandardMesse
 */
/*--------------------------------------------------------------------------*/
class StandardMesse {
/*--------------------------------------------------------------------------*/
  int WoTag;                     //0 = so, 6 = sa, 7 = egal
  int Tag;                       //0 = egal, 1 -31: Tag des Monats
  int Monat;                     // 0 = egal, 1-12: Monat
  int imMonat;                    // 0= egal, 1-4:im Monat, 5: letzter im Monat
  String feiertag = new String(); //Aschermittwoch, Gründonnerstag, Karfreitag, Ostern, Christi Himmelfahrt, Pfingsten, Fronleichnam
  MesseKalender uhrzeit = new MesseKalender();
  Point Soll = new Point(-1,-1);  // Anzahl Ministranten, Ministranten für Weihrauch
}

