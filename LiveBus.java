import java.util.*;

/**
 * LiveBus — Hyderabad TGSRTC Real-Time Tracker
 * Single-file Java Console Application
 *
 * Run in VS Code terminal:
 *   javac LiveBus.java
 *   java LiveBus
 */
public class LiveBus {

    // ════════════════════════════════════════════════════════════
    //  ANSI COLOURS
    // ════════════════════════════════════════════════════════════
    static final String RESET   = "\u001B[0m";
    static final String BOLD    = "\u001B[1m";
    static final String DIM     = "\u001B[2m";
    static final String RED     = "\u001B[31m";
    static final String GREEN   = "\u001B[32m";
    static final String YELLOW  = "\u001B[33m";
    static final String BLUE    = "\u001B[34m";
    static final String MAGENTA = "\u001B[35m";
    static final String CYAN    = "\u001B[36m";
    static final String WHITE   = "\u001B[37m";
    static final String ORANGE  = "\u001B[38;5;214m";

    // ════════════════════════════════════════════════════════════
    //  BUS MODEL
    // ════════════════════════════════════════════════════════════
    static class Bus {
        String num, name, type, from, to;
        List<String> stops;
        int arr, occ;
        String freq, first, last, status, fare, dist, dur;

        Bus(String num, String name, String type, String from, String to,
            List<String> stops, int arr, String freq, String first, String last,
            int occ, String status, String fare, String dist, String dur) {
            this.num = num; this.name = name; this.type = type;
            this.from = from; this.to = to; this.stops = stops;
            this.arr = arr; this.freq = freq; this.first = first;
            this.last = last; this.occ = occ; this.status = status;
            this.fare = fare; this.dist = dist; this.dur = dur;
        }

        String typeLabel() {
            return switch (type) {
                case "ordinary"      -> "Ordinary";
                case "metro-express" -> "Metro Express";
                case "metro-deluxe"  -> "Metro Deluxe";
                case "metro-luxury"  -> "Metro Luxury AC";
                case "pushpak"       -> "Pushpak Airport";
                case "suburban"      -> "Sub-Urban";
                default              -> type;
            };
        }

        String typeColor() {
            return switch (type) {
                case "ordinary"      -> CYAN;
                case "metro-express" -> ORANGE;
                case "metro-deluxe"  -> MAGENTA;
                case "metro-luxury"  -> GREEN;
                case "pushpak"       -> RED;
                case "suburban"      -> YELLOW;
                default              -> WHITE;
            };
        }

        String arrText()  { return arr <= 1 ? "Arriving Now" : arr + " min"; }
        String occLabel() { return occ < 50 ? "Low" : occ < 75 ? "Moderate" : "High"; }
        String occColor() { return occ < 50 ? GREEN : occ < 75 ? YELLOW : RED; }
        String arrColor() { return arr <= 5 ? GREEN : arr <= 12 ? YELLOW : WHITE; }
        String statusLabel() { return "on-time".equals(status) ? "On Time" : "Delayed"; }
        String statusColor() { return "on-time".equals(status) ? GREEN : YELLOW; }
    }

    // ════════════════════════════════════════════════════════════
    //  BUS DATASET  —  50+ TGSRTC Hyderabad Routes
    // ════════════════════════════════════════════════════════════
    static final List<Bus> BUSES = Arrays.asList(

        // ── METRO EXPRESS ──────────────────────────────────────
        new Bus("1J","Jiyaguda – Secunderabad","metro-express","Jiyaguda","Secunderabad",
            Arrays.asList("Jiyaguda","Afzalgunj","Koti","YMCA","Chilkalguda","RTC X Road","Musheerabad","Padmarao Nagar","Secunderabad"),
            5,"Every 15 min","05:30","23:00",68,"on-time","Rs.15-25","14 km","38 min"),

        new Bus("1P","Alwal – Charminar","metro-express","Alwal","Charminar",
            Arrays.asList("Alwal","JBS","Patny","Secunderabad","Chilkalguda","Padmarao Nagar","Musheerabad","RTC X Road","YMCA","Koti","Charminar"),
            8,"Every 20 min","05:45","22:30",72,"on-time","Rs.20-30","22 km","55 min"),

        new Bus("2C","Secunderabad – Barkas","metro-express","Secunderabad","Barkas",
            Arrays.asList("Secunderabad","RTC X Road","S Mutt","BKP","Kachiguda","Imlibun","Afzalgunj","Charminar","C.Gutta","Barkas"),
            10,"Every 20 min","05:30","22:00",55,"on-time","Rs.15-25","18 km","48 min"),

        new Bus("2J","Secunderabad – Jiyaguda","metro-express","Secunderabad","Jiyaguda",
            Arrays.asList("Secunderabad","Musheerabad","RTC X Road","S Mutt","BKP","Kachiguda","Imlibun","Afzalgunj","Chudi Bazar","Jiyaguda"),
            12,"Every 20 min","06:00","22:00",45,"on-time","Rs.15-25","16 km","45 min"),

        new Bus("3","Kushaiguda – Afzalgunj","metro-express","Kushaiguda","Afzalgunj",
            Arrays.asList("Kushaiguda","Moula Ali","Tarnaka","Osmania University","YMCA","Koti","Afzalgunj"),
            6,"Every 15 min","05:20","23:30",80,"on-time","Rs.15-20","16 km","42 min"),

        new Bus("3D","Dammaiguda – Afzalgunj","metro-express","Dammaiguda","Afzalgunj",
            Arrays.asList("Dammaiguda","Nagaram","Moula Ali","Tarnaka","Vidyanagar","Koti","Afzalgunj"),
            15,"Every 30 min","06:00","21:30",40,"on-time","Rs.18-28","20 km","52 min"),

        new Bus("3H","ECIL – Afzalgunj","metro-express","ECIL X Road","Afzalgunj",
            Arrays.asList("ECIL X Road","Moula Ali","Tarnaka","Osmania University","YMCA","Koti","Afzalgunj"),
            9,"Every 18 min","05:30","23:00",70,"on-time","Rs.15-25","18 km","45 min"),

        new Bus("5K","Mehdipatnam – Zoo Park","metro-express","Mehdipatnam","Zoo Park",
            Arrays.asList("Mehdipatnam","Masab Tank","Lakdi Ka Pool","Boats Club","Sangeeth","Secunderabad Stn","Afzalgunj","Madina","City College","Bahadurpura","Zoo Park"),
            7,"Every 15 min","05:15","22:45",65,"on-time","Rs.20-30","24 km","58 min"),

        new Bus("5M","Secunderabad – Birla Mandir","metro-express","Secunderabad","Birla Mandir",
            Arrays.asList("Secunderabad","Paradise","Ranigunj","Tank Bund","Secretariat","Birla Mandir"),
            4,"Every 12 min","05:00","00:00",88,"delayed","Rs.12-18","10 km","30 min"),

        new Bus("8A","Secunderabad – Charminar","metro-express","Secunderabad Stn","Charminar",
            Arrays.asList("Secunderabad Stn","Bata","Tank Bund","Liberty","Abids","Afzalgunj","Charminar"),
            3,"Every 10 min","04:45","00:30",90,"on-time","Rs.15-20","14 km","35 min"),

        new Bus("8M","Secunderabad – Charminar via Nampally","metro-express","Secunderabad Stn","Charminar",
            Arrays.asList("Secunderabad Stn","Bata","Tank Bund","AG Office","Nampally","Afzalgunj","Charminar"),
            8,"Every 15 min","05:30","23:30",75,"on-time","Rs.15-20","13 km","38 min"),

        new Bus("9K","Jeedimetla – Charminar","metro-express","Apurupa Colony","Charminar",
            Arrays.asList("Apurupa Colony","Jeedimetla","Moosapet","Abids","Koti","Afzalgunj","Charminar"),
            11,"Every 20 min","05:30","22:30",60,"on-time","Rs.18-28","20 km","52 min"),

        new Bus("10","Secunderabad – Sanathnagar","metro-express","Secunderabad Stn","Sanathnagar",
            Arrays.asList("Secunderabad Stn","Paradise","Begumpet","ESI","Erragadda","Sanathnagar"),
            6,"Every 15 min","05:30","23:00",55,"on-time","Rs.15-22","12 km","35 min"),

        new Bus("10H","Secunderabad – Kondapur","metro-express","Secunderabad Stn","Kondapur",
            Arrays.asList("Secunderabad Stn","Patny","Ameerpet","Cyber Towers","Kothaguda X Road","Kondapur"),
            5,"Every 12 min","05:00","23:30",85,"on-time","Rs.20-30","18 km","45 min"),

        new Bus("10K","KPHB – Secunderabad","metro-express","KPHB Colony","Secunderabad Stn",
            Arrays.asList("KPHB Colony","Kukatpally","Ameerpet","Greenlands","Sangeeth","Secunderabad Stn"),
            7,"Every 15 min","05:15","23:00",78,"on-time","Rs.18-25","16 km","42 min"),

        new Bus("113K","Kukatpally – Uppal Depot","metro-express","Kukatpally","Uppal Depot",
            Arrays.asList("Kukatpally","Ameerpet","Kachiguda","Secretariat","N Guda","BKP","Amberpet","Ramanthapur","Uppal","Uppal Depot"),
            13,"Every 25 min","05:30","22:00",65,"on-time","Rs.22-35","28 km","70 min"),

        new Bus("113M","Uppal – Mehdipatnam","metro-express","Uppal","Mehdipatnam",
            Arrays.asList("Uppal","Ramanthapur","Amberpet","Tilaknagar","BKP","N Guda","Himayathnagar","Secretariat","Lakdi Ka Pool","Mehdipatnam"),
            9,"Every 18 min","05:20","23:00",72,"on-time","Rs.22-32","26 km","65 min"),

        new Bus("147","Kondapur – ECIL","metro-express","Kondapur","ECIL X Road",
            Arrays.asList("Kondapur","Kothaguda","LV Prasad Eye Hospital","Begumpet","Secunderabad","ECIL","ECIL X Road"),
            16,"Every 30 min","06:00","21:30",42,"on-time","Rs.20-30","24 km","60 min"),

        // ── METRO DELUXE ───────────────────────────────────────
        new Bus("9X","Jeedimetla – Charminar (Deluxe)","metro-deluxe","Apurupa Colony","Charminar",
            Arrays.asList("Apurupa Colony","Jeedimetla","Moosapet","IDPL","Balanagar","Nampally","Afzalgunj","Charminar"),
            14,"Every 25 min","05:45","22:00",50,"on-time","Rs.22-35","22 km","55 min"),

        new Bus("9Y","Yousufguda – Charminar","metro-deluxe","Yousufguda","Charminar",
            Arrays.asList("Yousufguda","Ameerpet","Nampally","M Market","Afzalgunj","Charminar"),
            10,"Every 20 min","05:30","22:30",60,"on-time","Rs.18-28","14 km","38 min"),

        new Bus("102C","Balapur – Secunderabad","metro-deluxe","Balapur","Secunderabad Stn",
            Arrays.asList("Balapur","Chandrayangutta","Womens College","Musheerabad","Secunderabad Stn"),
            18,"Every 35 min","06:00","21:00",38,"on-time","Rs.25-40","30 km","75 min"),

        new Bus("107H","Saroornagar – Secunderabad","metro-deluxe","Saroornagar","Secunderabad Stn",
            Arrays.asList("Saroornagar","Kothapet X Road","Womens College","Chilkalguda","Secunderabad Stn"),
            20,"Every 35 min","06:00","21:00",35,"on-time","Rs.22-35","22 km","55 min"),

        new Bus("156J","NGO Colony – Jubilee Hills","metro-deluxe","NGO Colony","Jubilee Hills",
            Arrays.asList("NGO Colony","LB Nagar","DSNR","Lakdi Ka Pool","Punjagutta","Jubilee Hills C Post"),
            22,"Every 40 min","06:30","20:30",30,"on-time","Rs.25-38","26 km","65 min"),

        new Bus("127J","Koti – Jubilee Hills","metro-deluxe","Koti","Jubilee Hills",
            Arrays.asList("Koti","Abids","Nampally","Lakdi Ka Pool","Masab Tank","Road No 12","Apollo","Jubilee Hills"),
            16,"Every 30 min","05:45","22:00",48,"on-time","Rs.20-32","20 km","52 min"),

        // ── METRO LUXURY AC ────────────────────────────────────
        new Bus("218","Mehdipatnam – ECIL (Volvo AC)","metro-luxury","Mehdipatnam","ECIL X Road",
            Arrays.asList("Mehdipatnam","Masab Tank","Lakdi Ka Pool","Secretariat","Himayathnagar","Koti","Musheerabad","Secunderabad","ECIL X Road"),
            8,"Every 20 min","05:30","23:30",60,"on-time","Rs.45-80","26 km","50 min"),

        new Bus("219","Miyapur – ECIL (Volvo AC)","metro-luxury","Miyapur X Road","ECIL X Road",
            Arrays.asList("Miyapur X Road","BHEL","Kukatpally","KPHB","Ameerpet","Secunderabad","ECIL X Road"),
            12,"Every 25 min","05:45","23:00",55,"on-time","Rs.50-90","30 km","60 min"),

        new Bus("226C","Secunderabad – BHEL (AC)","metro-luxury","Secunderabad","BHEL",
            Arrays.asList("Secunderabad","Boyanpally","Balanagar","Kukatpally","KPHB","Miyapur","BHEL"),
            15,"Every 30 min","06:00","22:00",42,"on-time","Rs.50-85","28 km","58 min"),

        new Bus("217","CBS – Patancheru (AC)","metro-luxury","CBS Charminar","Patancheru Bus Terminal",
            Arrays.asList("CBS Charminar","Afzalgunj","Nampally","Secretariat","Ameerpet","Balanagar","Patancheru Bus Terminal"),
            20,"Every 40 min","06:00","21:30",35,"on-time","Rs.55-95","36 km","70 min"),

        // ── PUSHPAK AIRPORT ────────────────────────────────────
        new Bus("PUSHPAK-1","Pushpak Airport – LB Nagar","pushpak","Airport (RGIA)","LB Nagar",
            Arrays.asList("Airport (RGIA)","Shamshabad","Upperguda","Rajendranagar","Mehdipatnam","LB Nagar"),
            25,"Every 30 min","04:00","00:30",55,"on-time","Rs.100-150","30 km","55 min"),

        new Bus("PUSHPAK-2","Pushpak Airport – Hitech City","pushpak","Airport (RGIA)","Hitech City",
            Arrays.asList("Airport (RGIA)","Shamshabad","ORR","Gachibowli","Madhapur","Hitech City"),
            30,"Every 30 min","04:00","00:30",48,"on-time","Rs.120-160","32 km","60 min"),

        new Bus("PUSHPAK-3","Pushpak Airport – Secunderabad","pushpak","Airport (RGIA)","Secunderabad Bus Stn",
            Arrays.asList("Airport (RGIA)","Shamshabad","ORR","Mehdipatnam","Nampally","Secunderabad Bus Stn"),
            35,"Every 60 min","04:00","23:30",40,"on-time","Rs.130-170","38 km","75 min"),

        new Bus("PUSHPAK-4","Pushpak Airport – Kukatpally","pushpak","Airport (RGIA)","Kukatpally",
            Arrays.asList("Airport (RGIA)","Shamshabad","ORR","Gachibowli","Madhapur","Kukatpally"),
            40,"Every 60 min","04:30","23:00",35,"delayed","Rs.130-170","35 km","70 min"),

        // ── ORDINARY ───────────────────────────────────────────
        new Bus("1","Afzalgunj – Charminar","ordinary","Afzalgunj Central Library","Charminar",
            Arrays.asList("Afzalgunj Central Library","Mozamjahi Market","Charminar Bus Station"),
            5,"Every 10 min","05:30","23:00",85,"on-time","Rs.7-12","4 km","18 min"),

        new Bus("1B","Charminar – Jubilee Bus Station","ordinary","Charminar","Jubilee Bus Station",
            Arrays.asList("Charminar","Koti","Nampally","Abids","Ameerpet","Jubilee Bus Station"),
            8,"Every 15 min","05:30","22:30",78,"on-time","Rs.10-18","12 km","35 min"),

        new Bus("2U","Uppuguda – Secunderabad","ordinary","Uppuguda","Secunderabad",
            Arrays.asList("Uppuguda","Charminar","Kachiguda","S Mutt","RTC X Road","Musheerabad","Secunderabad"),
            10,"Every 18 min","05:30","22:30",70,"on-time","Rs.12-20","14 km","38 min"),

        new Bus("7","MGBS – Abids – Secunderabad","ordinary","MGBS","Secunderabad",
            Arrays.asList("MGBS","Koti","Abids","Basheerbagh","Punjagutta","Secunderabad"),
            6,"Every 12 min","05:00","23:30",90,"on-time","Rs.10-18","12 km","32 min"),

        new Bus("7B","MGBS – Basheerbagh","ordinary","MGBS","Basheerbagh",
            Arrays.asList("MGBS","Koti","Abids","Basheerbagh"),
            4,"Every 10 min","05:00","23:30",82,"on-time","Rs.8-14","6 km","20 min"),

        new Bus("20","MGBS – Barkas – Charminar","ordinary","MGBS","Barkas",
            Arrays.asList("MGBS","Koti","Afzalgunj","Charminar","C Gutta","Barkas"),
            9,"Every 18 min","05:15","22:45",68,"on-time","Rs.10-18","12 km","35 min"),

        new Bus("65S","Shakepet – Charminar","ordinary","Shakepet Darga","Charminar",
            Arrays.asList("Shakepet Darga","Mehdipatnam","Masab Tank","Lakdi Ka Pool","Afzalgunj","Charminar"),
            13,"Every 22 min","05:45","22:00",60,"on-time","Rs.12-20","16 km","42 min"),

        new Bus("115","Uppal – Koti","ordinary","Uppal","Koti",
            Arrays.asList("Uppal","Ramanthapur","Amberpet","Golnaka","Nimboliadda","Chatta Ghat","Koti"),
            11,"Every 20 min","05:30","22:30",72,"on-time","Rs.12-20","18 km","48 min"),

        new Bus("277","MGBS – Ibrahimpatnam","ordinary","MGBS","Ibrahimpatnam Bus Depot",
            Arrays.asList("MGBS","Koti","Amberpet","Uppal X Road","Uppal","LB Nagar","Ibrahimpatnam Bus Depot"),
            20,"Every 35 min","06:00","21:00",45,"on-time","Rs.18-30","30 km","70 min"),

        new Bus("45HK","Kondapur – Koti","ordinary","Kondapur Bus Depot","Koti Bus Terminal",
            Arrays.asList("Kondapur Bus Depot","Madhapur","Ameerpet","Abids","Koti Bus Terminal"),
            15,"Every 25 min","05:45","22:00",65,"on-time","Rs.15-25","20 km","52 min"),

        new Bus("253H","Koti – Harshaguda","ordinary","Koti Womens College","Harshaguda",
            Arrays.asList("Koti Womens College","Amberpet","Uppal X Road","Uppal","Harshaguda"),
            18,"Every 30 min","06:00","21:30",40,"on-time","Rs.14-22","20 km","50 min"),

        new Bus("171C","Srinivas Nagar – CBS","ordinary","Srinivas Nagar","Central Bus Station",
            Arrays.asList("Srinivas Nagar","Balanagar","Moosapet","Borabanda","Ameerpet","Nampally","CBS"),
            16,"Every 28 min","05:50","22:00",55,"on-time","Rs.14-24","18 km","48 min"),

        new Bus("152G","Ganeshpuri – Nampally","ordinary","Ganeshpuri Colony","Nampally",
            Arrays.asList("Ganeshpuri Colony","Balanagar","Moosapet","Ameerpet","Punjagutta","Nampally"),
            12,"Every 22 min","05:30","22:30",62,"on-time","Rs.12-20","16 km","42 min"),

        new Bus("8X","Secunderabad – Ranigunj Depot","ordinary","Secunderabad Bus Stn","Ranigunj Bus Depot",
            Arrays.asList("Secunderabad Bus Stn","Paradise","Ranigunj","Ranigunj Bus Depot"),
            3,"Every 8 min","04:30","00:00",88,"on-time","Rs.8-12","4 km","15 min"),

        new Bus("188","Mehdipatnam – Shamshabad","ordinary","Mehdipatnam","Shamshabad",
            Arrays.asList("Mehdipatnam","Masab Tank","Golconda","Attapur","Rajendranagar","Shamshabad"),
            25,"Every 45 min","06:30","20:30",38,"on-time","Rs.20-32","28 km","65 min"),

        new Bus("16","ECIL – Secunderabad – Airport","ordinary","ECIL X Road","Airport",
            Arrays.asList("ECIL X Road","Neredmet","Secunderabad Stn","Plaza","Airport"),
            30,"Every 60 min","06:00","20:00",30,"on-time","Rs.25-40","35 km","80 min"),

        // ── SUB-URBAN ──────────────────────────────────────────
        new Bus("500","Jagadgirigutta – Bachannapet","suburban","Jagadgirigutta Bus Stn","Bachannapet Bus Stn",
            Arrays.asList("Jagadgirigutta Bus Stn","Medchal","Shamirpet","Keesara","Ghatkesar","Bhongir","Yadagirigutta","Jangaon","Bachannapet Bus Stn"),
            45,"Every 90 min","06:00","19:00",55,"on-time","Rs.60-120","98 km","180 min"),

        new Bus("24S","Patancheru – ECIL","suburban","Patancheru Bus Terminal","ECIL X Road",
            Arrays.asList("Patancheru Bus Terminal","Balanagar","Kukatpally","Ameerpet","Secunderabad","Malkajgiri","ECIL X Road"),
            25,"Every 50 min","05:30","21:00",48,"on-time","Rs.30-55","45 km","100 min"),

        new Bus("90L","LB Nagar – Suchitra","suburban","LB Nagar Ring Road","Suchitra X Road",
            Arrays.asList("LB Nagar Ring Road","DSNR","Uppal","Malkajgiri","ECIL","Yapral","Secunderabad","Alwal","Suchitra X Road"),
            40,"Every 80 min","06:00","20:00",42,"delayed","Rs.35-65","52 km","120 min"),

        new Bus("242RG","Kushaiguda – ECIL (Short)","suburban","Kushaiguda Depot","ECIL Bus Terminal",
            Arrays.asList("Kushaiguda Depot","Moula Ali","Malkajgiri","ECIL Bus Terminal"),
            15,"Every 30 min","05:30","22:00",50,"on-time","Rs.12-20","8 km","28 min"),

        new Bus("1V","NGO Colony – Yapral","suburban","NGO Colony","Yapral",
            Arrays.asList("NGO Colony","LB Nagar","DSNR","Chatta Ghat","Koti","YMCA","RTC X Road","Musheerabad","Secunderabad","Afzalgunj","CBS","Chilkalguda","Padmarao Nagar","Yapral"),
            35,"Every 70 min","05:45","20:30",40,"on-time","Rs.40-70","58 km","140 min")
    );

    // ════════════════════════════════════════════════════════════
    //  LINEAR SEARCH  O(n)
    // ════════════════════════════════════════════════════════════
    static List<Bus> linearSearch(String query, int mode) {
        List<Bus> results = new ArrayList<>();
        String q = query.toLowerCase().trim();
        if (q.isEmpty()) return results;

        for (Bus b : BUSES) {                        // O(n) — visits every bus
            boolean match = switch (mode) {
                case 1 ->                            // Bus Number mode
                    b.num.toLowerCase().contains(q) ||
                    b.name.toLowerCase().contains(q);
                case 2 ->                            // Stop / Area mode
                    b.from.toLowerCase().contains(q) ||
                    b.to.toLowerCase().contains(q) ||
                    b.stops.stream().anyMatch(s -> s.toLowerCase().contains(q));
                default ->                           // Route / Type mode
                    b.num.toLowerCase().contains(q) ||
                    b.name.toLowerCase().contains(q) ||
                    b.from.toLowerCase().contains(q) ||
                    b.to.toLowerCase().contains(q) ||
                    b.type.toLowerCase().contains(q) ||
                    b.typeLabel().toLowerCase().contains(q) ||
                    b.stops.stream().anyMatch(s -> s.toLowerCase().contains(q));
            };
            if (match) results.add(b);
        }
        return results;
    }

    // ════════════════════════════════════════════════════════════
    //  DISPLAY HELPERS
    // ════════════════════════════════════════════════════════════
    static String trunc(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 1) + "~";
    }

    static void printBanner() {
        System.out.println(ORANGE + BOLD);
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║       LIVE BUS — HYDERABAD TGSRTC REAL-TIME TRACKER          ║");
        System.out.println("║       Telangana State Road Transport Corporation             ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝" + RESET);
        System.out.println(DIM + "  Routes:721  Fleet:9094  Stops:3221  Passengers:6M+  Depots:99" + RESET);
        System.out.println(GREEN + "  ● LIVE " + DIM + " | 040-30102829 | tgsrtc.telangana.gov.in" + RESET + "\n");
    }

    static void printMenu() {
        System.out.println(BOLD + "━━━━━━━━━━━━━━━━━━  MAIN MENU  ━━━━━━━━━━━━━━━━━━" + RESET);
        System.out.println("  " + CYAN + "[1]" + RESET + " Search by Bus Number   (e.g. 8A, 10H, 218)");
        System.out.println("  " + CYAN + "[2]" + RESET + " Search by Stop / Area  (e.g. ECIL, Charminar)");
        System.out.println("  " + CYAN + "[3]" + RESET + " Search by Route / Type (e.g. Airport, Ordinary)");
        System.out.println("  " + CYAN + "[4]" + RESET + " Browse All Routes");
        System.out.println("  " + CYAN + "[5]" + RESET + " Filter by Service Type");
        System.out.println("  " + CYAN + "[6]" + RESET + " View Network Stats");
        System.out.println("  " + RED  + "[0]" + RESET + " Exit");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.print(BOLD + "  Choice: " + RESET);
    }

    static void printCard(Bus b) {
        String tc = b.typeColor();
        int bars = b.occ / 5;
        String occBar = b.occColor() + "█".repeat(bars) + RESET + DIM + "░".repeat(20 - bars) + RESET;

        // Stop preview
        StringBuilder sp = new StringBuilder();
        int lim = Math.min(5, b.stops.size());
        for (int i = 0; i < lim; i++) {
            sp.append(b.stops.get(i));
            if (i < lim - 1) sp.append(" › ");
        }
        if (b.stops.size() > 5) sp.append(" ›…(").append(b.stops.size()).append(" stops)");

        System.out.println(DIM + "  ┌────────────────────────────────────────────────────────────┐" + RESET);
        System.out.printf ("  │ " + tc + BOLD + "%-10s" + RESET + "  %-33s " + tc + "%-13s" + RESET + " │%n",
            b.num, trunc(b.name, 33), b.typeLabel());
        System.out.printf ("  │  " + DIM + "FROM" + RESET + " %-22s " + DIM + "→  TO" + RESET + " %-21s │%n",
            trunc(b.from, 22), trunc(b.to, 21));
        System.out.printf ("  │  Next: " + b.arrColor() + "%-11s" + RESET +
                            " Freq: %-16s  Fare: " + GREEN + "%-7s" + RESET + "  │%n",
            b.arrText(), b.freq, b.fare);
        System.out.printf ("  │  Dist: %-9s  Time: %-11s  Status: %-10s  │%n",
            b.dist, b.dur, b.statusColor() + b.statusLabel() + RESET);
        System.out.printf ("  │  Occ: %s %3d%% %-9s                                 │%n",
            occBar, b.occ, "(" + b.occLabel() + ")");
        System.out.printf ("  │  " + DIM + "Stops:" + RESET + " %-54s │%n", trunc(sp.toString(), 54));
        System.out.println(DIM + "  └────────────────────────────────────────────────────────────┘" + RESET);
    }

    static void printFullDetails(Bus b) {
        String tc = b.typeColor();
        System.out.println("\n" + tc + BOLD + "  ══════════════════════════════════════════" + RESET);
        System.out.println(tc + BOLD + "  BUS " + b.num + " — " + b.name + RESET);
        System.out.println(tc + BOLD + "  ══════════════════════════════════════════" + RESET);
        System.out.printf("  Type      : %s%s%s%n", tc, b.typeLabel(), RESET);
        System.out.printf("  From      : %s%n", b.from);
        System.out.printf("  To        : %s%n", b.to);
        System.out.printf("  Distance  : %s      Journey: %s%n", b.dist, b.dur);
        System.out.printf("  Fare      : %s%s%s%n", GREEN, b.fare, RESET);
        System.out.printf("  Frequency : %s%n", b.freq);
        System.out.printf("  First Bus : %s   Last Bus: %s%n", b.first, b.last);
        System.out.printf("  Next Arr  : %s%s%s%n", b.arrColor(), b.arrText(), RESET);
        System.out.printf("  Status    : %s%s%s%n", b.statusColor(), b.statusLabel(), RESET);
        System.out.printf("  Occupancy : %s%d%% (%s)%s%n", b.occColor(), b.occ, b.occLabel(), RESET);

        System.out.println(BOLD + "\n  Route Timeline:" + RESET);
        for (int i = 0; i < b.stops.size(); i++) {
            if (i == 0)
                System.out.println(GREEN + "  ◉ [START] " + b.stops.get(i) + RESET);
            else if (i == b.stops.size() - 1)
                System.out.println(RED + "  ◉ [END]   " + b.stops.get(i) + RESET);
            else
                System.out.println(DIM + "  │ Stop " + String.format("%02d", i) + "  " + b.stops.get(i) + RESET);
        }
        System.out.println();
    }

    static void printTable(List<Bus> list) {
        System.out.printf(BOLD + "\n  %-12s %-30s %-16s %-13s %-10s %-9s %-9s%n" + RESET,
            "Bus No.", "Route Name", "Type", "Next Arrival", "Fare", "Distance", "Status");
        System.out.println(DIM + "  " + "─".repeat(103) + RESET);
        for (Bus b : list) {
            System.out.printf("  " + b.typeColor() + BOLD + "%-12s" + RESET +
                " %-30s " + b.typeColor() + "%-16s" + RESET +
                " %-13s %-10s %-9s %s%n",
                b.num, trunc(b.name, 29), b.typeLabel(),
                b.arrText(), b.fare, b.dist,
                b.statusColor() + b.statusLabel() + RESET);
        }
        System.out.println();
    }

    static void printStats() {
        long ord = BUSES.stream().filter(b -> b.type.equals("ordinary")).count();
        long mex = BUSES.stream().filter(b -> b.type.equals("metro-express")).count();
        long mdx = BUSES.stream().filter(b -> b.type.equals("metro-deluxe")).count();
        long mlx = BUSES.stream().filter(b -> b.type.equals("metro-luxury")).count();
        long psh = BUSES.stream().filter(b -> b.type.equals("pushpak")).count();
        long sub = BUSES.stream().filter(b -> b.type.equals("suburban")).count();
        long onT = BUSES.stream().filter(b -> b.status.equals("on-time")).count();

        System.out.println(BOLD + "\n  TGSRTC HYDERABAD — NETWORK STATISTICS" + RESET);
        System.out.println(DIM + "  ────────────────────────────────────────" + RESET);
        System.out.println("  City Routes       : " + ORANGE + "721"     + RESET);
        System.out.println("  Fleet Size        : " + ORANGE + "9,094"   + RESET);
        System.out.println("  Bus Stops         : " + ORANGE + "3,221"   + RESET);
        System.out.println("  Daily Passengers  : " + ORANGE + "6 Million+" + RESET);
        System.out.println("  Depots            : " + ORANGE + "99"      + RESET);
        System.out.println(DIM + "  ────────────────────────────────────────" + RESET);
        System.out.println("  Ordinary          : " + CYAN    + ord + " routes" + RESET);
        System.out.println("  Metro Express     : " + ORANGE  + mex + " routes" + RESET);
        System.out.println("  Metro Deluxe      : " + MAGENTA + mdx + " routes" + RESET);
        System.out.println("  Metro Luxury AC   : " + GREEN   + mlx + " routes" + RESET);
        System.out.println("  Pushpak Airport   : " + RED     + psh + " routes" + RESET);
        System.out.println("  Sub-Urban         : " + YELLOW  + sub + " routes" + RESET);
        System.out.println(DIM + "  ────────────────────────────────────────" + RESET);
        System.out.println("  On Time : " + GREEN + onT + RESET + "   Delayed : " + YELLOW + (BUSES.size() - onT) + RESET + "\n");
    }

    // ════════════════════════════════════════════════════════════
    //  MAIN — Interactive Loop
    // ════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        printBanner();

        while (true) {
            printMenu();
            String choice = sc.nextLine().trim();

            switch (choice) {

                case "1" -> {
                    System.out.print("\n  Enter bus number (e.g. 8A, 10H, 218): ");
                    String q = sc.nextLine().trim();
                    List<Bus> r1 = linearSearch(q, 1);
                    showResults(r1, q, sc);
                }

                case "2" -> {
                    System.out.print("\n  Enter stop or area (e.g. Charminar, ECIL, MGBS): ");
                    String q = sc.nextLine().trim();
                    List<Bus> r2 = linearSearch(q, 2);
                    showResults(r2, q, sc);
                }

                case "3" -> {
                    System.out.print("\n  Enter destination or type (e.g. Airport, Ordinary): ");
                    String q = sc.nextLine().trim();
                    List<Bus> r3 = linearSearch(q, 3);
                    showResults(r3, q, sc);
                }

                case "4" -> {
                    printTable(BUSES);
                    askDetail(BUSES, sc);
                }

                case "5" -> {
                    System.out.println(BOLD + "\n  Select Service Type:" + RESET);
                    System.out.println("  " + CYAN    + "[1]" + RESET + " Ordinary");
                    System.out.println("  " + ORANGE  + "[2]" + RESET + " Metro Express");
                    System.out.println("  " + MAGENTA + "[3]" + RESET + " Metro Deluxe");
                    System.out.println("  " + GREEN   + "[4]" + RESET + " Metro Luxury AC");
                    System.out.println("  " + RED     + "[5]" + RESET + " Pushpak Airport");
                    System.out.println("  " + YELLOW  + "[6]" + RESET + " Sub-Urban");
                    System.out.print("  Choice: ");
                    String t = sc.nextLine().trim();
                    String type = switch (t) {
                        case "1" -> "ordinary";
                        case "2" -> "metro-express";
                        case "3" -> "metro-deluxe";
                        case "4" -> "metro-luxury";
                        case "5" -> "pushpak";
                        case "6" -> "suburban";
                        default  -> "all";
                    };
                    List<Bus> filtered = new ArrayList<>();
                    for (Bus b : BUSES) if ("all".equals(type) || b.type.equals(type)) filtered.add(b);
                    printTable(filtered);
                    askDetail(filtered, sc);
                }

                case "6" -> {
                    printStats();
                    pause(sc);
                }

                case "0" -> {
                    System.out.println("\n  Thank you for using LiveBus! Safe travels.\n");
                    sc.close();
                    return;
                }

                default -> System.out.println("\n  " + RED + "Invalid choice. Enter 0–6." + RESET + "\n");
            }
        }
    }

    // ── Show search results as cards ─────────────────────────────
    static void showResults(List<Bus> results, String query, Scanner sc) {
        System.out.println();
        if (results.isEmpty()) {
            System.out.println(RED + "  ✗ No buses found for \"" + query + "\"" + RESET);
            System.out.println(DIM + "    Try a different number, stop name, or area." + RESET);
        } else {
            System.out.println(BOLD + "  RESULTS" + RESET + DIM + " ──" + RESET +
                ORANGE + " " + results.size() + " route" + (results.size() != 1 ? "s" : "") + " found" + RESET +
                DIM + " for " + RESET + CYAN + "\"" + query + "\"" + RESET + "\n");
            for (Bus b : results) printCard(b);
            System.out.print("\n  Enter bus number for full details (or press ENTER to skip): ");
            String pick = sc.nextLine().trim();
            if (!pick.isEmpty()) {
                results.stream().filter(b -> b.num.equalsIgnoreCase(pick)).findFirst()
                    .ifPresentOrElse(LiveBus::printFullDetails,
                        () -> System.out.println("\n  " + RED + "Not found in results." + RESET + "\n"));
            }
        }
        pause(sc);
    }

    // ── Ask for detail after table ────────────────────────────────
    static void askDetail(List<Bus> list, Scanner sc) {
        System.out.print("  Enter bus number for full details (or press ENTER to skip): ");
        String pick = sc.nextLine().trim();
        if (!pick.isEmpty()) {
            list.stream().filter(b -> b.num.equalsIgnoreCase(pick)).findFirst()
                .ifPresentOrElse(LiveBus::printFullDetails,
                    () -> System.out.println("\n  " + RED + "Bus not found." + RESET + "\n"));
        }
        pause(sc);
    }

    static void pause(Scanner sc) {
        System.out.print(DIM + "\n  Press ENTER to return to menu..." + RESET);
        sc.nextLine();
        System.out.println();
    }
}
