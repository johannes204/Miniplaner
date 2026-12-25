/*  FeldInformationen.java */

import java.awt.*;
  /**
   * 
   */
/*--------------------------------------------------------------------------*/
public class FeldInformationen {
/*--------------------------------------------------------------------------*/
                              /** Mesee mit MesseKalender() identifiziert,
                               * MesseKalender()als Ersatz 
                               * vom new Time(0) in J++                     */
  MesseKalender Messe = new MesseKalender(0);
                              /** Zusatzkommentar zum Gottesdienst       */
  String Kommentar = "";
                              /** ob "j" oder "n" in der Datei (Farbe)      */
  boolean Marker;
                              /** x = Anzahl Ministranten,
                               *  y = Ministranten für Weihrauch            */
  Point Soll; 
                              /** Ministrant kann ministrieren = true,
                               *  sonst false                               */
  boolean kannMinie[] = new boolean[MinieSize.NUMBER_MINIES];
                              /** 0 = leer; 1 = X; 2 = W */
  byte Inf[] = new byte[MinieSize.NUMBER_MINIES];
  
  static byte MINISTRIEREN_POSSIBLE = 0;             /* Feld leer           */
  static byte MINISTRIEREN_NORMAL = 1;               /* Feld "X"            */
  static byte MINISTRIEREN_WEIHRAUCH = 2;            /* Feld "W"            */
}

