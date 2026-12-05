package encuestas.repositorio;

import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import org.bson.Document;
import org.bson.conversions.Bson;

import com.mongodb.client.AggregateIterable;
import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Accumulators;
import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.Filters;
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
	public List<Encuesta> getByActivas() throws RepositorioException {
		Instant ahora = Instant.now();
		Date fecha = Date.from(ahora);

		Bson menorque = Filters.lte("apertura", fecha);
		Bson mayorque = Filters.gte("cierre", fecha);

		Bson filtro = Filters.and(Arrays.asList(menorque, mayorque));

		return getCollection().find(filtro).into(new ArrayList<Encuesta>());
	}

	@Override
	public List<Encuesta> getBySinVotos() throws RepositorioException, EntidadNoEncontrada {

		// Versión con Aggregates
		Bson unwind = Aggregates.unwind("$opciones");
		
		Bson group = Aggregates.group("$_id", Accumulators.first("titulo", "$titulo"),
				
				Accumulators.sum("nVotos", new Document("$size", "$opciones.votos")));
		
		Bson match = Aggregates.match(Filters.eq("nVotos", 0));		

		AggregateIterable<Document> documentos = coleccionSinCodificar.aggregate(Arrays.asList(unwind, group, match));
		/*
		//Versión con Document

		Document ud = new Document("$unwind", "$opciones");

		Document gd = new Document("$group",
				new Document().append("_id", "$_id").append("titulo", new Document("$first", "$titulo"))
						.append("nVotos", new Document("$sum", new Document("$size", "$opciones.votos"))));

		Document md = new Document("$match", new Document("nVotos", 0));
	
		documentos = coleccionSinCodificar.aggregate(Arrays.asList(ud, gd, md));
	*/
		List<String> ids = new ArrayList<String>();
		for (Document d : documentos) {
			ids.add(d.getString("_id"));
		}
		Document filtro = new Document("_id", new Document("$in", ids));
		return collection.find(filtro).into(new ArrayList<Encuesta>());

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

		FindIterable<Document> documentos = coleccionSinCodificar.find()
				.projection(Projections.include("_id", "titulo"));
		for (Document documento : documentos) {
			EncuestaResumen resumen = new EncuestaResumen(documento.getString("_id"), documento.getString("titulo"));

			resultado.add(resumen);
		}

		return resultado;
	}

}
