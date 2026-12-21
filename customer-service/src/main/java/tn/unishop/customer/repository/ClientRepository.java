
package tn.unishop.customer.repository;

import tn.unishop.customer.model.Client;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.Optional;

@Repository
public class ClientRepository {

    private final JdbcTemplate jdbcTemplate;

    public ClientRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Client> rowMapper = (rs, rowNum) -> {
        Client c = new Client();

        c.setId(rs.getInt("id"));
        c.setNom(rs.getString("nom"));
        c.setPrenom(rs.getString("prenom"));
        c.setEmail(rs.getString("email"));
        c.setTelephone(rs.getString("telephone"));
        c.setAdresse(rs.getString("adresse"));

        if (rs.getTimestamp("date_creation") != null) {
            c.setDateCreation(
                    rs.getTimestamp("date_creation").toLocalDateTime()
            );
        }

        return c;
    };

    public List<Client> findAll() {
        String sql = "SELECT * FROM clients ORDER BY nom";
        return jdbcTemplate.query(sql, rowMapper);
    }

    public Optional<Client> findById(int id) {
        String sql = "SELECT * FROM clients WHERE id = ?";

        List<Client> result = jdbcTemplate.query(
                sql, rowMapper, id
        );

        return result.stream().findFirst();
    }

    public Client save(Client client) {
        String sql = """
            INSERT INTO clients
            (nom, prenom, email, telephone, adresse)
            VALUES (?, ?, ?, ?, ?)
            """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, client.getNom());
            ps.setString(2, client.getPrenom());
            ps.setString(3, client.getEmail());
            ps.setString(4, client.getTelephone());
            ps.setString(5, client.getAdresse());
            return ps;
        }, keyHolder);

        Number generatedId = keyHolder.getKey();
        if (generatedId == null) {
            throw new IllegalStateException(
                    "Impossible de récupérer l'identifiant du client créé."
            );
        }

        client.setId(generatedId.intValue());
        return client;
    }

    public boolean update(Client client) {
        String sql = """
            UPDATE clients
            SET nom = ?, prenom = ?, email = ?,
                telephone = ?, adresse = ?
            WHERE id = ?
            """;

        return jdbcTemplate.update(
                sql,
                client.getNom(),
                client.getPrenom(),
                client.getEmail(),
                client.getTelephone(),
                client.getAdresse(),
                client.getId()
        ) > 0;
    }

    public boolean delete(int id) {
        return jdbcTemplate.update(
                "DELETE FROM clients WHERE id = ?", id
        ) > 0;
    }
}
