package encuestas.modelo;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;

import javax.persistence.ElementCollection;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

import org.bson.codecs.pojo.annotations.BsonIgnore;


@Entity
public class Opcion {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	protected Integer id;
	private String texto;
	@ElementCollection(fetch = FetchType.LAZY)
	private Set<String> votos = new HashSet<>();
	
	public Opcion() { // POJO
		
	}
	
	public Opcion(String texto) {
		this.texto = texto;
	}
	
	public String getTexto() {
		return texto;
	}
	public void setTexto(String texto) {
		this.texto = texto;
	}
	public Set<String> getVotos() {
		return votos;
	}
	public void setVotos(HashSet<String> votos) {
		this.votos = votos;
	}
	
	// Propiedad calculada
	@BsonIgnore
	public int getNumeroVotos() {		
		return this.votos.size();
	}
	
	@Override
	public String toString() {
		return "Opcion [texto=" + texto + ", votos=" + votos + "]";
	}

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}
	
	
}
