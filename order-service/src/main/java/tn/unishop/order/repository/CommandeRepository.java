
package tn.unishop.order.repository;

import tn.unishop.order.model.Commande;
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
public class CommandeRepository {

    private final JdbcTemplate jdbcTemplate;

    public CommandeRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Commande> rowMapper = (rs, rowNum) -> {
        Commande c = new Commande();

        c.setId(rs.getInt("id"));
        c.setNomClient(rs.getString("nom_client"));
        c.setEmailClient(rs.getString("email_client"));
        c.setProduitId(rs.getInt("produit_id"));
        c.setQuantite(rs.getInt("quantite"));
        c.setPrixUnitaire(rs.getBigDecimal("prix_unitaire"));
        c.setMontantTotal(rs.getBigDecimal("montant_total"));
        c.setStatut(rs.getString("statut"));

        if (rs.getTimestamp("date_commande") != null) {
            c.setDateCommande(
                    rs.getTimestamp("date_commande").toLocalDateTime()
            );
        }

        return c;
    };

    public List<Commande> findAll() {
        String sql = "SELECT * FROM commandes ORDER BY date_commande DESC";
        return jdbcTemplate.query(sql, rowMapper);
    }

    public Optional<Commande> findById(int id) {
        String sql = "SELECT * FROM commandes WHERE id = ?";

        List<Commande> result = jdbcTemplate.query(
                sql, rowMapper, id
        );

        return result.stream().findFirst();
    }

    public Commande save(Commande commande) {
        String sql = """
            INSERT INTO commandes
            (nom_client, email_client, produit_id, quantite,
             prix_unitaire, montant_total, statut)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, commande.getNomClient());
            ps.setString(2, commande.getEmailClient());
            ps.setInt(3, commande.getProduitId());
            ps.setInt(4, commande.getQuantite());
            ps.setBigDecimal(5, commande.getPrixUnitaire());
            ps.setBigDecimal(6, commande.getMontantTotal());
            ps.setString(7, commande.getStatut());
            return ps;
        }, keyHolder);

        Number generatedId = keyHolder.getKey();
        if (generatedId == null) {
            throw new IllegalStateException(
                    "Impossible de récupérer l'identifiant de la commande créée."
            );
        }

        commande.setId(generatedId.intValue());
        return commande;
    }
}
