
package tn.unishop.product.repository;

import tn.unishop.product.model.Produit;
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
public class ProduitRepository {

    private final JdbcTemplate jdbcTemplate;

    public ProduitRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final RowMapper<Produit> rowMapper = (rs, rowNum) ->
            new Produit(
                    rs.getInt("id"),
                    rs.getString("nom"),
                    rs.getString("description"),
                    rs.getBigDecimal("prix"),
                    rs.getString("categorie"),
                    rs.getInt("stock")
            );

    public List<Produit> findAll() {
        String sql = "SELECT * FROM produits ORDER BY nom";
        return jdbcTemplate.query(sql, rowMapper);
    }

    public Optional<Produit> findById(int id) {
        String sql = "SELECT * FROM produits WHERE id = ?";

        List<Produit> result = jdbcTemplate.query(
                sql, rowMapper, id
        );

        return result.stream().findFirst();
    }

    public Produit save(Produit produit) {
        String sql = """
                INSERT INTO produits
                (nom, description, prix, categorie, stock)
                VALUES (?, ?, ?, ?, ?)
                """;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS
            );
            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setString(4, produit.getCategorie());
            ps.setInt(5, produit.getStock());
            return ps;
        }, keyHolder);

        Number generatedId = keyHolder.getKey();
        if (generatedId == null) {
            throw new IllegalStateException(
                    "Impossible de récupérer l'identifiant du produit créé."
            );
        }

        produit.setId(generatedId.intValue());
        return produit;
    }

    public boolean update(Produit produit) {
        String sql = """
                UPDATE produits
                SET nom = ?, description = ?, prix = ?,
                    categorie = ?, stock = ?
                WHERE id = ?
                """;

        return jdbcTemplate.update(
                sql,
                produit.getNom(),
                produit.getDescription(),
                produit.getPrix(),
                produit.getCategorie(),
                produit.getStock(),
                produit.getId()
        ) > 0;
    }

    public boolean delete(int id) {
        return jdbcTemplate.update(
                "DELETE FROM produits WHERE id = ?", id
        ) > 0;
    }


    public boolean reserverStock(int id, int quantite) {
        String sql = """
            UPDATE produits
            SET stock = stock - ?
            WHERE id = ? AND stock >= ?
            """;

        return jdbcTemplate.update(
                sql,
                quantite,
                id,
                quantite
        ) > 0;
    }

    public boolean libererStock(int id, int quantite) {
        String sql = """
            UPDATE produits
            SET stock = stock + ?
            WHERE id = ?
            """;

        return jdbcTemplate.update(sql, quantite, id) > 0;
    }

}
