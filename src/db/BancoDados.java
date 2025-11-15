package world.db;

import world.model.City;
import world.model.Country;
import world.model.CountryLanguage;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class BancoDados {
    private Connection conn;
    public boolean status = false;

    public BancoDados() {
        this.conn = null;
    }

    /**
     * Conecta ao banco de dados APENAS se a conexão estiver nula ou fechada.
     */
    public boolean ConectarBancoDados() {
        try {
            if (this.conn != null && !this.conn.isClosed()) {
                this.status = true;
                return true; // Já está conectado
            }
            
            String driverName = "com.mysql.cj.jdbc.Driver"; 
            Class.forName(driverName);

            String serverName = "localhost";
            String mydatabase = "world";
            String url = "jdbc:mysql://" + serverName + "/" + mydatabase + "?useSSL=false&serverTimezone=UTC";
            String username = "root";
            String password = "senha";
            
            this.conn = DriverManager.getConnection(url, username, password);
            this.conn.setAutoCommit(false); // Manteremos controle da transação

            if (this.conn != null) {
                this.status = true;
            } else {
                this.status = false;
            }
        } catch (ClassNotFoundException e) {
            this.status = false;
            System.out.println("O driver especificado nao foi encontrado. (Verifique se o .JAR do MySQL Connector/J está em 'Bibliotecas')");
        } catch (SQLException e) {
            this.status = false;
            System.out.println("Nao foi possivel conectar ao Banco de Dados: " + e.getMessage());
        }
        return this.status;
    }

    /**
     * Fecha a conexão com o banco de dados.
     */
    public boolean FecharTransacao() {
        try {
            if (this.conn != null && !this.conn.isClosed()) {
                this.conn.close();
                this.status = false;
            }
            return true;
        } catch (SQLException e) {
            System.out.println("Erro ao fechar o banco de dados!");
            return false;
        }
    }

    // ***********************************************
    // NOVO MÉTODO INSERT (Seguro)
    // ***********************************************
    public boolean insertCity(City city) {
        String sql = "INSERT INTO city (Name, CountryCode, District, Population) VALUES (?, ?, ?, ?)";
        PreparedStatement stmt = null;
        try {
            if (!ConectarBancoDados()) {
                return false; // Não conectou
            }
            
            stmt = this.conn.prepareStatement(sql);
            stmt.setString(1, city.getName());
            stmt.setString(2, city.getCountryCode());
            stmt.setString(3, city.getDistrict());
            stmt.setInt(4, city.getPopulation());
            
            stmt.executeUpdate();
            this.conn.commit();
            return true;
            
        } catch (SQLException ex) {
            System.out.println("Erro na transação (Insert): " + ex.getMessage());
            try {
                if (this.conn != null) this.conn.rollback();
            } catch (SQLException e) {
                System.out.println("Erro no rollback: " + e.getMessage());
            }
            return false;
        } finally {
             try {
                if (stmt != null) stmt.close();
                FecharTransacao(); // Fecha a conexão após a transação
            } catch (SQLException e) {
                System.out.println("Erro ao fechar recursos: " + e.getMessage());
            }
        }
    }

    // ***********************************************
    // NOVO MÉTODO UPDATE (Seguro)
    // ***********************************************
     public boolean updateCity(City city) {
        String sql = "UPDATE city SET Name = ?, CountryCode = ?, District = ?, Population = ? WHERE ID = ?";
        PreparedStatement stmt = null;
        try {
            if (!ConectarBancoDados()) {
                return false;
            }
            
            stmt = this.conn.prepareStatement(sql);
            stmt.setString(1, city.getName());
            stmt.setString(2, city.getCountryCode());
            stmt.setString(3, city.getDistrict());
            stmt.setInt(4, city.getPopulation());
            stmt.setInt(5, city.getID()); // ID é o último parâmetro
            
            stmt.executeUpdate();
            this.conn.commit();
            return true;
            
        } catch (SQLException ex) {
            System.out.println("Erro na transação (Update): " + ex.getMessage());
            try {
                if (this.conn != null) this.conn.rollback();
            } catch (SQLException e) {
                System.out.println("Erro no rollback: " + e.getMessage());
            }
            return false;
        } finally {
             try {
                if (stmt != null) stmt.close();
                FecharTransacao(); // Fecha a conexão após a transação
            } catch (SQLException e) {
                System.out.println("Erro ao fechar recursos: " + e.getMessage());
            }
        }
    }

    // ***********************************************
    // NOVO MÉTODO DELETE (Seguro)
    // ***********************************************
    public boolean deleteCity(int id) {
        String sql = "DELETE FROM city WHERE ID = ?";
        PreparedStatement stmt = null;
        try {
            if (!ConectarBancoDados()) {
                return false;
            }
            
            stmt = this.conn.prepareStatement(sql);
            stmt.setInt(1, id);
            
            stmt.executeUpdate();
            this.conn.commit();
            return true;
            
        } catch (SQLException ex) {
            System.out.println("Erro na transação (Delete): " + ex.getMessage());
             try {
                if (this.conn != null) this.conn.rollback();
            } catch (SQLException e) {
                System.out.println("Erro no rollback: " + e.getMessage());
            }
            return false;
        } finally {
             try {
                if (stmt != null) stmt.close();
                FecharTransacao(); // Fecha a conexão após a transação
            } catch (SQLException e) {
                System.out.println("Erro ao fechar recursos: " + e.getMessage());
            }
        }
    }
    
    // Métodos de SELECT
    // (Gerenciam a própria conexão)
    
    public ArrayList<City> selectCity(String sql) {
        ResultSet rs;
        PreparedStatement stmt;
        ArrayList<City> ListaRegistro = new ArrayList<>();
        try {
            if (!ConectarBancoDados()) {
                return ListaRegistro; // Retorna lista vazia se não conectar
            }

            stmt = this.conn.prepareStatement(sql);
            rs = stmt.executeQuery();
            while (rs.next()) {
                City city = new City();
                city.setID(rs.getInt("ID"));
                city.setName(rs.getString("Name"));
                city.setCountryCode(rs.getString("CountryCode"));
                city.setDistrict(rs.getString("District"));
                city.setPopulation(rs.getInt("Population"));
                ListaRegistro.add(city);
            }
            rs.close();
            stmt.close();
            
        } catch (SQLException ex) {
            System.out.println("Erro na leitura (City): " + ex.getMessage());
        } finally {
            FecharTransacao(); // Fecha a conexão após o select
        }
        return ListaRegistro;
    }

    public ArrayList<Country> selectCountry(String sql) {
        ResultSet rs;
        PreparedStatement stmt;
        ArrayList<Country> ListaRegistro = new ArrayList<>();
        try {
             if (!ConectarBancoDados()) {
                return ListaRegistro;
             }
           
            stmt = this.conn.prepareStatement(sql);
            rs = stmt.executeQuery();
            while (rs.next()) {
                Country country = new Country();
                country.setCode(rs.getString("Code"));
                country.setName(rs.getString("Name"));
                // Outros campos podem ser adicionados se necessário
                ListaRegistro.add(country);
            }
             rs.close();
            stmt.close();
            
        } catch (SQLException ex) {
            System.out.println("Erro na leitura (Country): " + ex.getMessage());
        } finally {
            FecharTransacao(); // Fecha a conexão após o select
        }
        return ListaRegistro;
    }

    // Não estamos usando este, mas pode ficar
    public ArrayList<CountryLanguage> selectLanguage(String sql) {
        ResultSet rs;
        PreparedStatement stmt;
        ArrayList<CountryLanguage> ListaRegistro = new ArrayList<>();
        try {
             if (!ConectarBancoDados()) {
                 return ListaRegistro;
             }
            
            stmt = this.conn.prepareStatement(sql);
            rs = stmt.executeQuery();
            while (rs.next()) {
                CountryLanguage lang = new CountryLanguage();
                lang.setCountryCode(rs.getString("CountryCode"));
                lang.setLanguage(rs.getString("Language"));
                lang.setIsOfficial(rs.getString("IsOfficial"));
                lang.setPercentage(rs.getFloat("Percentage"));
                ListaRegistro.add(lang);
            }
             rs.close();
            stmt.close();
            
        } catch (SQLException ex) {
            System.out.println("Erro na leitura (CountryLanguage): " + ex.getMessage());
        } finally {
            FecharTransacao();
        }
        return ListaRegistro;
    }
}