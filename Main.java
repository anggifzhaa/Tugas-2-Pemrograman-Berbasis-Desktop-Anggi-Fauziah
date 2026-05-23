import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Locale;
import java.util.Scanner;

public class Main {
    static Scanner sc = new Scanner(System.in);
    static NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));

    public static void main(String[] args) {
        ArrayList<Menu> menus = new ArrayList<>();
        seedMenus(menus);

        while (true) {
            System.out.println("\n==== APLIKASI RESTORAN SEDERHANA ====");
            System.out.println("1. Pesan (Pelanggan)");
            System.out.println("2. Manajemen Menu (Pemilik)");
            System.out.println("3. Keluar");
            System.out.print("Pilih menu: ");
            String choice = sc.nextLine().trim();

            if (choice.equals("1")) {
                pelangganFlow(menus);
            } else if (choice.equals("2")) {
                manajemenFlow(menus);
            } else if (choice.equals("3")) {
                System.out.println("Terima kasih, sampai jumpa.");
                break;
            } else {
                System.out.println(choice);
            }
        }
    }

    static void seedMenus(ArrayList<Menu> menus) {
        menus.add(new Menu("Ayam Taliwang", 35000, "Makanan"));
        menus.add(new Menu("Cumi Balado", 30000, "Makanan"));
        menus.add(new Menu("Nasi Liwet", 25000, "Makanan"));
        menus.add(new Menu("Tumis Kangkung", 20000, "Makanan"));
        menus.add(new Menu("Teh Tarik", 15000, "Minuman"));
        menus.add(new Menu("Jus Alpukat", 18000, "Minuman"));
        menus.add(new Menu("Kopi", 15000, "Minuman"));
        menus.add(new Menu("Air Putih", 10000, "Minuman"));
    }

    static void tampilkanDaftarBerformat(ArrayList<Menu> menus) {
        System.out.println("\n=== DAFTAR MENU ===");
        for (int i = 0; i < menus.size(); i++) {
            Menu m = menus.get(i);
            System.out.println((i + 1) + ". " + m.getNama() + " (" + m.getKategori() + ") - Rp " + nf.format(m.getHarga()));
        }
    }

    static void pelangganFlow(ArrayList<Menu> menus) {
        ArrayList<Integer> orderMenuIndex = new ArrayList<>();
        ArrayList<Integer> orderJumlah = new ArrayList<>();

        System.out.println("\n--- MENU PESANAN PELANGGAN ---");
        tampilkanDaftarBerformat(menus);

        while (true) {
            System.out.println("Masukkan nomor menu (atau 'selesai'): ");
            String in = sc.nextLine().trim();
            if (in.equalsIgnoreCase("selesai")) break;

            int nomor;
            try {
                nomor = Integer.parseInt(in);
            } catch (NumberFormatException e) {
                System.out.println("Input tidak valid.");
                continue;
            }

            if (nomor < 1 || nomor > menus.size()) {
                System.out.println("Nomor menu tidak tersedia.");
                continue;
            }

            System.out.println("Jumlah: ");
            int jumlah = Integer.parseInt(sc.nextLine().trim());
            if (jumlah <= 0) {
                System.out.println("Jumlah harus lebih dari 0.");
                continue;
            }

            orderMenuIndex.add(nomor - 1);
            orderJumlah.add(jumlah);
            System.out.println("Ditambahkan: " + menus.get(nomor - 1).getNama() + " x" + jumlah);
        }

        if (orderMenuIndex.isEmpty()) {
            System.out.println("Tidak ada pesanan. Kembali ke menu utama.");
            return;
        }

        hitungDanCetakStruk(menus, orderMenuIndex, orderJumlah);
    }

    static void hitungDanCetakStruk(ArrayList<Menu> menus, ArrayList<Integer> idxs, ArrayList<Integer> jumlahs) {
        int subtotal = 0;
        boolean adaMinuman = false;
        ArrayList<Integer> minumanIndicesInOrder = new ArrayList<>();

        for (int k = 0; k < idxs.size(); k++) {
            int mi = idxs.get(k);
            Menu m = menus.get(mi);
            int harga = m.getHarga() * jumlahs.get(k);
            subtotal += harga;
            if (m.getKategori().equalsIgnoreCase("Minuman")) {
                adaMinuman = true;
                minumanIndicesInOrder.add(k);
            }
        }

        double diskon = 0.0;
        double bogoDiskon = 0.0;

        if (subtotal > 100000) {
            diskon = subtotal * 0.10;
        } else if (subtotal > 50000 && adaMinuman) {
            int hargaMaxMinuman = 0;
            for (int pos : minumanIndicesInOrder) {
                Menu m = menus.get(idxs.get(pos));
                if (m.getHarga() > hargaMaxMinuman) {
                    hargaMaxMinuman = m.getHarga();
                }
            }
            bogoDiskon = hargaMaxMinuman;
        }

        double subtotalSetelahPromo = subtotal - diskon - bogoDiskon;
        double pajak = subtotalSetelahPromo * 0.10;
        int biayaPelayanan = 20000;
        double totalAkhir = subtotalSetelahPromo + pajak + biayaPelayanan;

        System.out.println("\n==== STRUK PEMESANAN ====");
        for (int k = 0; k < idxs.size(); k++) {
            Menu m = menus.get(idxs.get(k));
            int totalItem = m.getHarga() * jumlahs.get(k);
            System.out.println(m.getNama() + " x" + jumlahs.get(k) + " = Rp " + totalItem);
        }
        System.out.println("------------------------------------");
        System.out.println("Subtotal: Rp " + nf.format(subtotal));
        if (diskon > 0) System.out.print("Diskon 10%: -Rp " + nf.format((int)diskon));
        if (bogoDiskon > 0) System.out.print("Promo Minuman Gratis: - Rp " + nf.format((int)bogoDiskon));
        System.out.println("Subtotal setelah promo: Rp " + nf.format((int)subtotalSetelahPromo));
        System.out.println("Pajak 10%: Rp " + nf.format((int)pajak));
        System.out.println("Biaya pelayanan: Rp " + nf.format(biayaPelayanan));
        System.out.println("Total Bayar: Rp " + nf.format((int)totalAkhir));
        System.out.println("==== TERIMA KASIH ====");
    }

    static void manajemenFlow(ArrayList<Menu> menus) {
        while (true) {
            System.out.println("\n--- MENU MANAJEMEN ---");
            System.out.println("1. Tambah menu");
            System.out.println("2. Ubah harga");
            System.out.println("3. Hapus menu");
            System.out.println("4. Lihat daftar menu");
            System.out.println("5. Kembali");
            System.out.println("Pilih: ");
            String pilihan = sc.nextLine().trim();

            if (pilihan.equals("1")) tambahMenu(menus);
            else if (pilihan.equals("2")) ubahHarga(menus);
            else if (pilihan.equals("3")) hapusMenu(menus);
            else if (pilihan.equals("4")) tampilkanDaftarBerformat(menus);
            else if (pilihan.equals("5")) break;
            else System.out.print("Pilihan tidak valid");
        }
    }

    static void tambahMenu(ArrayList<Menu> menus) {
        System.out.println("Nama menu baru: ");
        String nama = sc.nextLine().trim();
        System.out.println("Harga: ");
        int harga = Integer.parseInt(sc.nextLine().trim());
        System.out.println("Kategori (Makanan/Minuman): ");
        String kategori = sc.nextLine().trim();
        menus.add(new Menu(nama, harga, kategori));
        System.out.println("Menu berhasil ditambahkan");
    }

    static void ubahHarga(ArrayList<Menu> menus) {
        tampilkanDaftarBerformat(menus);
        System.out.println("Nomor menu yang akan diubah: ");
        int no = Integer.parseInt(sc.nextLine().trim());
        if (no < 1 || no > menus.size()) {
            System.out.println("Nomor tidak valid.");
            return;
        }

        Menu m = menus.get(no - 1);
        System.out.println("Anda memilih: " + m.getNama());
        System.out.println("Yakin ubah harga? (Ya/Tidak): ");
        String konf = sc.nextLine().trim();
        if (konf.equalsIgnoreCase("Ya")) {
            System.out.print("Masukkan harga baru: ");
            int hargaBaru = Integer.parseInt(sc.nextLine().trim());
            m.setHarga(hargaBaru);
            System.out.println("Harga berhasil diubah.");
        } else {
            System.out.println("Perubahan dibatalkan.");
        }
    }

    static void hapusMenu(ArrayList<Menu> menus) {
        tampilkanDaftarBerformat(menus);
        System.out.print("Masukkan nomor menu yang akan dihapus: ");
        int no = Integer.parseInt(sc.nextLine().trim());
        if (no < 1 || no > menus.size()) {
            System.out.println("Nomor tidak valid.");
            return;
        }

        Menu m = menus.get(no - 1);
        System.out.println("Anda memilih: " + m.getNama());
        System.out.print("Yakin hapus? (Ya/Tidak): ");
        String konf = sc.nextLine().trim();
        if (konf.equalsIgnoreCase("Ya")) {
            menus.remove(no - 1);
            System.out.println("Menu berhasil dihapus.");
        } else {
            System.out.println("Penghapusan dibatalkan.");
        }
    }
}