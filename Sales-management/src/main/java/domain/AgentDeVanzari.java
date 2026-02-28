package domain;

public class AgentDeVanzari {
    private String nume;
    private String parola;

    public AgentDeVanzari(String nume, String parola) {
        this.nume = nume;
        this.parola = parola;
    }

    public String getParola() {
        return parola;
    }

    public String getNume() {
        return nume;
    }

    public void setNume(String nume) {
        this.nume = nume;
    }

    public void setParola(String parola) {
        this.parola = parola;
    }

    @Override
    public String toString() {
        return "AdentDeVanzari{" +
                "nume='" + nume + '\'' +
                ", parola='" + parola + '\'' +
                '}';
    }
}
