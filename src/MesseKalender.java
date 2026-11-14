/* MesseKalender.java */
import java.util.*;
  /**
   * Diese Klasse ersetzt die "Time"-Klasse vom J++
   * und stellt ein Datum als GregorianCalendar dar.
   */
/*--------------------------------------------------------------------------*/
public class MesseKalender {
/*--------------------------------------------------------------------------*/
  GregorianCalendar cal;                /* Datum                            */
 
    
  /**
   * Aktuelles Datum
   */
  /*========================================================================*/
  public MesseKalender()  {
  /*========================================================================*/
    cal = new GregorianCalendar();
  }
  
  /**
   * Kein Datum vorhanden
   * @param <code>time</code> immer 0
   */
  /*========================================================================*/
    public MesseKalender(long time)    {
  /*========================================================================*/
    cal = new GregorianCalendar(0, 0, 0);
    if (time > 0)
      cal.setTimeInMillis(time);
    }
    
  /**
   * Datum wird vorgegeben.
   * Achtung:    in J++          in Java
   * Monat       1 - 12          0 - 11
   * Wochentag   0 - 6           1 - 7
   * 
   * @param <code>month</code> in J++ Darstellung
   */
  /*========================================================================*/
    public MesseKalender(int year, int month, int date, int hour, int minute)    {
  /*========================================================================*/
    cal = new GregorianCalendar(year, month - 1, date, hour, minute);
  }
    
  /**
   * Datum wird vorgegeben.
   * Achtung:    in J++          in Java
   * Monat       1 - 12          0 - 11
   * Wochentag   0 - 6           1 - 7
   * 
   * @param <code>month</code> in J++ Darstellung
   */
  /*========================================================================*/
  public MesseKalender(int year, int month, int date)    {
  /*========================================================================*/
    cal = new GregorianCalendar(year, month - 1, date);
  }
  
  /**
   * Ein positiver oder negativer Wert hinzuzählen
   * @param months
   */
  /*========================================================================*/
  public MesseKalender addMonths (int months) {
  /*========================================================================*/
    MesseKalender newcal = null;
    newcal = new MesseKalender(this.getYear(), this.getMonth(), 1);
    GregorianCalendar cal = newcal.getGregorianCalendar();
    cal.add(Calendar.MONTH, months);
    return (newcal);

  }
  
  /**
   * Ein positiver oder negativer Wert hinzuzählen
   * @param days
   */
  /*========================================================================*/
  public MesseKalender addDays (int days) {
  /*========================================================================*/
    MesseKalender newcal = null;
    newcal = new MesseKalender(this.getYear(), this.getMonth(), this.getDay());
    GregorianCalendar cal = newcal.getGregorianCalendar();
    cal.add(Calendar.DATE, days);
    return (newcal);
  }
  
  /*========================================================================*/
  private GregorianCalendar getGregorianCalendar() {
  /*========================================================================*/
    GregorianCalendar newcal = cal;
    return newcal;
  }
  
  /**
   * @return     the value 0 if the time represented by the argument
   *             is equal to the time represented by this Calendar;
   *             a value less than 0 if the time of this Calendar 
   *             is before the time represented by the argument;
   *             and a value greater than 0 if the time of this Calendar
   *             is after the time represented by the argument.
   */
  /*========================================================================*/
  public int compareTo(MesseKalender obj) {
  /*========================================================================*/
    int value;
    value = cal.compareTo(obj.cal);
    return value;
  }
  

  
  /**
   * Vergleich  MesseKalender
   */
  /*========================================================================*/
  public boolean equals(MesseKalender obj) {
  /*========================================================================*/
    if (cal.equals(obj.cal))
        return (true);
    return (false);
  } 
  
  /**
   * @return MesseKalender (gleiche Instanz)
   */
   /*========================================================================*/
   public MesseKalender getDate() {
  /*========================================================================*/
    MesseKalender newcal = this;
    return newcal;
   } 
  /**
   * Jahr
   */
  /*========================================================================*/
  public int getYear() {
  /*========================================================================*/
    int value = - 1;
    if (cal != null) {
      value = cal.get(Calendar.YEAR);
     }
    return value;
  } 
  
  /**
   * Monat
   * Achtung:    in J++          in Java
   * Monat       1 - 12          0 - 11
   * 
   * @return <code>Monat</code> in J++ Darstellung
   */
  /*========================================================================*/
  public int getMonth() {
  /*========================================================================*/
    int value = - 1;
    if (cal != null) {
      value = cal.get(Calendar.MONTH);
      value = value + 1;
     }
    return value;
  } 
  
  /**
   * Tag im Monat (1 - 31)
   */
  /*========================================================================*/
  public int getDay() {
  /*========================================================================*/
    int value = - 1;
    if (cal != null) {
      value = cal.get(Calendar.DAY_OF_MONTH);
     }
    return value;
  } 
  
  /**
   * Tag in der Woche (in Java : 1 = Sonntag - 7 = Samstag)
   *                  (in J++  : 0 = Sonntag - 6 = Samstag)
   *                  
   * @return <code>Tag in der Woche</code> in J++ Darstellung
   */
  /*========================================================================*/
  public int getDayOfWeek() {
  /*========================================================================*/
    int value = - 1;
    if (cal != null) {
      value = cal.get(Calendar.DAY_OF_WEEK);
      value = value - 1;                
    }
    return value;
  } 
  
  /**
   * Stunde
   */
  /*========================================================================*/
  public int getHour() {
  /*========================================================================*/
    int value = - 1;
    if (cal != null) {
      value = cal.get(Calendar.HOUR_OF_DAY);
    }
    return value;
  } 
  
  /**
   * Minute
   */
  /*========================================================================*/
  public int getMinute() {
  /*========================================================================*/
    int value = - 1;
    if (cal != null) {
      value = cal.get(Calendar.MINUTE);
    }
    return value;
  } 
  
  /**
   * Returns this Calendar's time value in milliseconds
   */
  /*========================================================================*/
  public long getTimeinMillis() {
  /*========================================================================*/
    long ret = cal.getTimeInMillis();
    return (ret);
  } 
  
  /*========================================================================*/
  public  void printCalendarInfo() {
  /*========================================================================*/
    //Aera
    int value = cal.get(Calendar.ERA);
/*
    if (value == cal.BC) {
      System.out.println("Aera.......: vor Christi Geburt");
    } else if (value == cal.AD) {
      System.out.println("Aera.......: Anno Domini");
    } else {
      System.out.println("Aera.......: unbekannt");
    }
*/
    //Datum
    System.out.println(
      "Datum......: " +
      cal.get(Calendar.DATE) + "." +
      (cal.get(Calendar.MONTH)+1) + "." +
      cal.get(Calendar.YEAR)
    );
    //Zeit
    System.out.println(
      "Zeit.......: " +
      cal.get(Calendar.HOUR_OF_DAY) + ":" +
      cal.get(Calendar.MINUTE) + ":" +
      cal.get(Calendar.SECOND) + " (+" +
      cal.get(Calendar.MILLISECOND) + " ms)"
    );
/*
     //Zeit, amerikanisch
    System.out.print(
      "Am.Zeit....: " +
      cal.get(Calendar.HOUR) + ":" +
      cal.get(Calendar.MINUTE) + ":" +
      cal.get(Calendar.SECOND)
    );
    value = cal.get(Calendar.AM_PM);
    if (value == cal.AM) {
      System.out.println(" AM");
    } else if (value == cal.PM) {
      System.out.println(" PM");
    }
    //Tag
    System.out.println(
      "Tag........: " +
      cal.get(Calendar.DAY_OF_YEAR) + ". im Jahr"
    );
    System.out.println(
      "             " +
      cal.get(Calendar.DAY_OF_MONTH) + ". im Monat"
    );
    //Woche
    System.out.println(
      "Woche......: " +
      cal.get(Calendar.WEEK_OF_YEAR) + ". im Jahr"
    );
    System.out.println(
      "             " +
      cal.get(Calendar.WEEK_OF_MONTH) + ". im Monat"
    );
*/
    //Wochentag
    System.out.print(
      "Wochentag..: " +
      cal.get(Calendar.DAY_OF_WEEK_IN_MONTH) +
      ". "
    );
    value = cal.get(Calendar.DAY_OF_WEEK);
    if (value == Calendar.SUNDAY) {
      System.out.print("Sonntag");
    } else if (value == Calendar.MONDAY) {
      System.out.print("Montag");
    } else if (value == Calendar.TUESDAY) {
      System.out.print("Dienstag");
    } else if (value == Calendar.WEDNESDAY) {
      System.out.print("Mittwoch");
    } else if (value == Calendar.THURSDAY) {
      System.out.print("Donnerstag");
    } else if (value == Calendar.FRIDAY) {
      System.out.print("Freitag");
    } else if (value == Calendar.SATURDAY) {
      System.out.print("Samstag");
    } else {
      System.out.print("unbekannt");
    }
    System.out.println(" im Monat");
/*
    //Zeitzone
    System.out.println(
      "Zeitzone...: " +
      cal.get(Calendar.ZONE_OFFSET)/3600000 +
      " Stunden"
    );
    System.out.println(
      "Sommerzeit.: " +
      cal.get(Calendar.DST_OFFSET)/3600000 +
      " Stunden"
    );
*/
  }
}

