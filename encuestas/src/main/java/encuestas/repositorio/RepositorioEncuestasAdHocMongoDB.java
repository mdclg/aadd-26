package encuestas.repositorio;

import java.io.IOException;
import java.util.ArrayList;

import java.util.List;

import org.bson.Document;

import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Projections;

import encuestas.modelo.Encuesta;
import encuestas.servicio.EncuestaResumen;
import repositorio.EntidadNoEncontrada;
import repositorio.RepositorioException;
import utils.PropertiesReader;

public class RepositorioEncuestasAdHocMongoDB extends RepositorioEncuestasMongoDB implements RepositorioEncuestasAdHoc {

	protected MongoCollection<Document> coleccionSinCodificar;

	public RepositorioEncuestasAdHocMongoDB() throws IOException {
		super();
		PropertiesReader properties = new PropertiesReader("mongo.properties");
		String collectionString = properties.getProperty("mongocollection");
		coleccionSinCodificar = database.getCollection(collectionString);
	}
	
	
	@Override
	public List<Encuesta> getBySinVotos() throws RepositorioException, EntidadNoEncontrada {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Encuesta> getByNumeroOpcionesMayorQue(int numero) throws RepositorioException {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Encuesta> getByVotante(String nombre) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<Object[]> getOpcionesPorVotos() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<EncuestaResumen> getResumen() throws RepositorioException {
		List<EncuestaResumen> resultado = new ArrayList<>();

		FindIterable<Document> documentos = coleccionSinCodificar.find().projection(Projections.include("_id", "titulo"));
		for (Document documento : documentos) {
		    EncuestaResumen resumen = new EncuestaResumen(
		            documento.getString("_id"),
		            documento.getString("titulo")
		    );

		    resultado.add(resumen);
		}

		return resultado;
	}

}
