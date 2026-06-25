package model;

import java.util.HashMap;
import java.util.Map;

public class MapeadorDeCodigos {

	private static final Map<String, String> DESCRICOES = new HashMap<>();
	private static final Map<String, String> CATEGORIAS = new HashMap<>();

	static {
		DESCRICOES.put("c", "Chuva"); 
		DESCRICOES.put("ec", "Encoberto com Chuvas Isoladas");
		DESCRICOES.put("ci", "Chuvas Isoladas");
		DESCRICOES.put("cl", "Céu Claro");
		DESCRICOES.put("pm", "Pancadas de Chuva pela Manhã");
		DESCRICOES.put("np", "Nublado e Pancadas de Chuva");
		DESCRICOES.put("pc", "Pancadas de Chuva");
		DESCRICOES.put("pn", "Parcialmente Nublado");
		DESCRICOES.put("vn", "Variação de Nebulosidade");
		DESCRICOES.put("cv", "Chuvisco");
		DESCRICOES.put("ch", "Chuvoso");
		DESCRICOES.put("t", "Tempestade");
		DESCRICOES.put("ps", "Predomínio de Sol");
		DESCRICOES.put("e", "Encoberto");
		DESCRICOES.put("n", "Nublado");
		DESCRICOES.put("g", "Geada");
		DESCRICOES.put("ne", "Neve");
		DESCRICOES.put("nd", "Não Definido");
		DESCRICOES.put("pnt", "Pancadas de Chuva à Noite");
		DESCRICOES.put("psc", "Possibilidade de Chuva");
		DESCRICOES.put("pcm", "Pancadas de Chuva pela Manhã");
		DESCRICOES.put("pct", "Possibilidade de Chuva à Tarde");
		DESCRICOES.put("pcn", "Possibilidade de Chuva à Noite");
		DESCRICOES.put("npt", "Nublado com Pancadas a Tarde");
		DESCRICOES.put("nct", "Nublado com Possibilidade de Chuva a Tarde");
		DESCRICOES.put("ncn", "Nublado com Possibilidade de Chuva a Noite");
		DESCRICOES.put("npm", "Nublado com Pancadas pela Manhã");
		DESCRICOES.put("ncm", "Nublado com Possibilidade de Chuva pela Manhã");
		DESCRICOES.put("npn", "Nublado com Pancadas a Noite");
		DESCRICOES.put("npp", "Nublado com Possibilidade de Chuva");
		DESCRICOES.put("pp", "Possibilidade de Pancadas de Chuva");
		DESCRICOES.put("cm", "Chuva pela Manhã");
		DESCRICOES.put("cn", "Chuva a Noite");
		DESCRICOES.put("pt", "Pancadas de Chuva a Tarde");
		DESCRICOES.put("lt", "Leste (Sem Dados)");

	
		CATEGORIAS.put("cl", "SUNNY");
		CATEGORIAS.put("ps", "SUNNY");

		CATEGORIAS.put("pn", "CLOUDY");
		CATEGORIAS.put("vn", "CLOUDY");
		CATEGORIAS.put("e", "CLOUDY");
		CATEGORIAS.put("n", "CLOUDY");

		CATEGORIAS.put("c", "RAINY"); 
		CATEGORIAS.put("ci", "RAINY");
		CATEGORIAS.put("pm", "RAINY");
		CATEGORIAS.put("np", "RAINY");
		CATEGORIAS.put("pc", "RAINY");
		CATEGORIAS.put("cv", "RAINY");
		CATEGORIAS.put("ch", "RAINY");
		CATEGORIAS.put("pnt", "RAINY");
		CATEGORIAS.put("psc", "RAINY");
		CATEGORIAS.put("pcm", "RAINY");
		CATEGORIAS.put("pct", "RAINY");
		CATEGORIAS.put("pcn", "RAINY");
		CATEGORIAS.put("npt", "RAINY");
		CATEGORIAS.put("nct", "RAINY");
		CATEGORIAS.put("ncn", "RAINY");
		CATEGORIAS.put("npm", "RAINY");
		CATEGORIAS.put("ncm", "RAINY");
		CATEGORIAS.put("npn", "RAINY");
		CATEGORIAS.put("npp", "RAINY");
		CATEGORIAS.put("pp", "RAINY");
		CATEGORIAS.put("cm", "RAINY");
		CATEGORIAS.put("cn", "RAINY");
		CATEGORIAS.put("pt", "RAINY");

		CATEGORIAS.put("t", "STORM");

		CATEGORIAS.put("g", "SNOW");
		CATEGORIAS.put("ne", "SNOW");

		CATEGORIAS.put("nd", "UNKNOWN");
		CATEGORIAS.put("lt", "UNKNOWN");
	}

	public static String getDescricao(String sigla) {
		if (sigla == null)
			return "Sem Dados";
		String siglaLower = sigla.trim().toLowerCase();
		return DESCRICOES.getOrDefault(siglaLower, "Condição: " + sigla);
	}

	public static String getCategoria(String sigla) {
		if (sigla == null)
			return "UNKNOWN";
		String siglaLower = sigla.trim().toLowerCase();
		return CATEGORIAS.getOrDefault(siglaLower, "UNKNOWN");
	}
}