/* DialogResult.java */
 
  /**
   * Größe (Hilfsklasse für Konstanten)
   */
/*--------------------------------------------------------------------------*/
class MinieSize    {
/*--------------------------------------------------------------------------*/
	                          /** max. Anzahl Ministranten insgesamt        */
  static int NUMBER_MINIES = 100;
                              /** max. Anzahl Messen insgesamt              */
  static int NUMBER_MESSEN = 50;
                              /** max. Anzahl Messen pro Tag                */
  static int NUMBER_DAY_MESSEN = 6;
                              /** max. Anzahl der Messen, bei denen ein
                               *  Ministrant nicht ministrieren kann        */
  static int NUMBER_MESSEN_KANNICHT = 10;
                              /** Erste Spalte mit Messe-Eintrag            */
  static int FIRST_COLUMN_MESSE = 2;
  
/*                                 Ministrant-Eintrag in "Minies.txt"-Datei
   <Ministrant Name="Name Vorname">
     <Geburtsdatum Datum="TT.MM.JJJ"/>
     <kann nicht ministrieren>
       <Tag="n" Stunde="nn.nn">
             .....
         <Tag="n" Stunde="nn.nn">
       </kann nicht ministrieren>
       <kann Weihrauch="x"/>
    </Ministrant> 
*/ 
  static String minamea = new String ("<Ministrant Name=");
  static String midatum = new String ("<Geburtsdatum Datum=");
  static String mikanna = new String ("<kann nicht ministrieren>");
  static int    mikanntdtag = 6;
  static int    mikanntdstunde = 17;
  static int    mikanntdminute = 20;
  static String mikannt = new String ("<Tag=\"t\" Stunde=\"ss.mm\">");
  static String mikanne = new String ("</kann nicht ministrieren>");
  static String miweicha = new String ("<kann Weihrauch=");
  static String minamee = new String ("</Ministrant>");
  static String mitokena = new String ("<");
  static String mitokene = new String (">");
  static String mitokenee = new String ("/>");
  static String midelims = new String ("\"");
  
/*                                 Parameter-Eintrag in "Einstellungen.txt"-Datei
  <Main Window>
    <Window Position X="30" Y="7"/>
    <Window Size Width="1175" Height="954"/>
    <Window State="0"/>
    <Window Autosave Time="1"/>
    <Window Sort Age="N"/>
  </Main Window> 
*/
  static String miwina = new String ("<Main Window>");
  static String miwinpos = new String ("<Window Position ");
  static String miwinposx = new String ("X=");
  static String miwinposy = new String ("Y=");
  static String miwinsize = new String ("<Window Size ");
  static String miwinsizew = new String ("Width=");
  static String miwinsizeh = new String ("Height=");
  static String miwinstate = new String ("<Window State=");
  static String miwinsave = new String ("<Window Autosave Time=");
  static String miwinage = new String ("<Window Sort Age=");
  static String miwine = new String ("</Main Window>");
  
/*                                 Parameter-Eintrag in "Ansicht.txt"-Datei
  <Ansicht Eigenschaften>
    <Eigenschaft Schriftart="Times New Roman"/>
    <Eigenschaft Schriftgroesse="14"/>
    <Eigenschaft Feldbreite="35"/>
    <Eigenschaft FeldHoehe="25"/>
    <Eigenschaft x-Abstand="5"/>
    <Eigenschaft y-Abstand="5"/>
    <Eigenschaft Messenfeldbreite="60"/>
    <Eigenschaft Namensfeldbreite="192"/>
  </Ansicht Eigenschaften>
*/
  static String miansa = new String ("<Ansicht Eigenschaften>");
  static String miansSchriftart = new String ("<Eigenschaft Schriftart=");
  static String miansSchriftgroesse = new String ("<Eigenschaft Schriftgroesse=");
  static String miansFeldbreite = new String ("<Eigenschaft Feldbreite=");
  static String miansFeldHoehe = new String ("<Eigenschaft FeldHoehe=");
  static String miansAbstandx = new String ("<Eigenschaft x-Abstand=");
  static String miansAbstandy = new String ("<Eigenschaft y-Abstand=");
  static String miansMessenfeldbreite = new String ("<Eigenschaft Messenfeldbreite=");
  static String miansNamensfeldbreite = new String ("<Eigenschaft Namensfeldbreite=");
  static String mianse = new String ("</Ansicht Eigenschaften>");
 }

