package model;

/** Data profil milik akun yang sedang digunakan. */
public class UserProfile {
    private final int idUser;
    private final String username;
    private final String role;
    private final boolean aktif;
    private final String namaLengkap;
    private final String email;
    private final String noHp;
    private final byte[] fotoProfil;

    public UserProfile(int idUser, String username, String role, boolean aktif,
            String namaLengkap, String email, String noHp, byte[] fotoProfil) {
        this.idUser = idUser;
        this.username = username;
        this.role = role;
        this.aktif = aktif;
        this.namaLengkap = namaLengkap;
        this.email = email;
        this.noHp = noHp;
        this.fotoProfil = fotoProfil == null ? null : fotoProfil.clone();
    }

    public int getIdUser() { return idUser; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public boolean isAktif() { return aktif; }
    public String getNamaLengkap() { return namaLengkap; }
    public String getEmail() { return email; }
    public String getNoHp() { return noHp; }
    public byte[] getFotoProfil() {
        return fotoProfil == null ? null : fotoProfil.clone();
    }
}
