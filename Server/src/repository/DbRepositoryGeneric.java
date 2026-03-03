package repository;

import domain.AbstractDomainObject;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class DbRepositoryGeneric implements DbRepository<AbstractDomainObject> {

    @Override
    public List<AbstractDomainObject> getAll(AbstractDomainObject param, String uslov) throws Exception {
        String sql = "SELECT * FROM " + param.vratiNazivTabele() + dodajUslov(uslov);

        try (
                Statement statement = getConnection().createStatement(); ResultSet rs = statement.executeQuery(sql)) {
            return param.vratiListu(rs);
        }
    }

    @Override
    public PreparedStatement add(AbstractDomainObject param) throws Exception {
        String sql = "INSERT INTO " + param.vratiNazivTabele()
                + " (" + param.vratiKoloneZaUbacivanje() + ") VALUES ("
                + param.vratiVrednostiZaUbacivanje() + ")";

        PreparedStatement ps = getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        ps.executeUpdate();
        return ps;
    }

    @Override
    public void edit(AbstractDomainObject param) throws Exception {
        String sql = "UPDATE " + param.vratiNazivTabele()
                + " SET " + param.vratiVrednostiZaIzmenu()
                + " WHERE " + param.vratiPrimarniKljuc();

        try (Statement statement = getConnection().createStatement()) {
            statement.executeUpdate(sql);
        }
    }

    @Override
    public void delete(AbstractDomainObject param) throws Exception {
        String sql = "DELETE FROM " + param.vratiNazivTabele()
                + " WHERE " + param.vratiPrimarniKljuc();

        try (Statement statement = getConnection().createStatement()) {
            statement.executeUpdate(sql);
        }
    }

    @Override
    public List<AbstractDomainObject> getAll() {
        throw new UnsupportedOperationException("Koristi getAll(param, uslov) kako bi repository znao tabelu.");
    }

    @Override
    public AbstractDomainObject get(AbstractDomainObject param, String uslov) throws Exception {
        String sql = "SELECT * FROM " + param.vratiNazivTabele() + dodajUslov(uslov);

        try (
                Statement statement = getConnection().createStatement(); ResultSet rs = statement.executeQuery(sql)) {
            List<AbstractDomainObject> lista = param.vratiListu(rs);
            if (lista.isEmpty()) {
                throw new Exception("Pogresni sifra ili email!");
            }
            return lista.get(0);
        }
    }

    private String dodajUslov(String uslov) {
        if (uslov == null || uslov.trim().isEmpty()) {
            return "";
        }
        return " " + uslov.trim();
    }

    private Connection getConnection() throws SQLException {
        Connection connection = DbConnectionFactory.getInstance().getConnection();
        if (connection == null) {
            throw new SQLException("Konekcija sa bazom nije uspostavljena.");
        }
        return connection;
    }
}
