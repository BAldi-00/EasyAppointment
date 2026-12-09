package view.ui;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** Modello di tabella generico: ogni colonna sa estrarre il proprio valore dall'oggetto della riga. */
public class ListTableModel<T> extends AbstractTableModel {
    /** Definizione di una colonna: titolo, funzione che estrae il valore e tipo del valore. */
    public record Colonna<T>(String titolo, Function<T, Object> valore, Class<?> tipo) {
        public Colonna(String titolo, Function<T, Object> valore) {
            this(titolo, valore, Object.class);
        }
    }

    private final List<Colonna<T>> colonne;
    private List<T> righe = new ArrayList<>();

    @SafeVarargs
    public ListTableModel(Colonna<T>... colonne) {
        this.colonne = List.of(colonne);
    }

    public void setRighe(List<T> nuove) {
        righe = new ArrayList<>(nuove);
        fireTableDataChanged();
    }

    public T getRiga(int indice) {
        return righe.get(indice);
    }

    public List<T> getRighe() {
        return righe;
    }

    @Override public int getRowCount() { return righe.size(); }
    @Override public int getColumnCount() { return colonne.size(); }
    @Override public String getColumnName(int c) { return colonne.get(c).titolo(); }
    @Override public Class<?> getColumnClass(int c) { return colonne.get(c).tipo(); }
    @Override public boolean isCellEditable(int r, int c) { return false; }

    @Override
    public Object getValueAt(int r, int c) {
        return colonne.get(c).valore().apply(righe.get(r));
    }
}
