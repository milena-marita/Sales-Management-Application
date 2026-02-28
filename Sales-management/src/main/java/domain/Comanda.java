package domain;

public class Comanda {
    private int idComanda;
    private int idProdus;
    private int cantitate;

    public Comanda(int idProdus, int cantitate) {
        this.idProdus = idProdus;
        this.cantitate = cantitate;
    }

    public int getIdComanda() {
        return idComanda;
    }

    public void setIdComanda(int idComanda) {
        this.idComanda = idComanda;
    }

    public int getIdProdus() {
        return idProdus;
    }

    public void setIdProdus(int idProdus) {
        this.idProdus = idProdus;
    }

    public int getCantitate() {
        return cantitate;
    }

    public void setCantitate(int cantitate) {
        this.cantitate = cantitate;
    }
}
