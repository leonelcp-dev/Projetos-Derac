package modulosGEFIC;

import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjuster;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;

import javax.swing.JOptionPane;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.csv.DuplicateHeaderMode;

import com.sun.jna.platform.win32.Shell32Util;
import com.sun.jna.platform.win32.ShlObj;

import dadosGerais.IdentificadoresPaginaWebGEFIC;
import dadosGerais.IdentificadoresPastasCompartilhadasCDIDRGEFIC;
import dadosGerais.MesesFormatados;
import dadosGerais.ParametrosArquivoGEFICFilas;
import dadosGerais.ParametrosArquivoGEFICFilasRelatorio;
import dadosGerais.ParametrosArquivoGEFICPacientePorEspecialidade;
import dadosGerais.ParametrosArquivoUrgenciaPlanilhaFinalizadoAgrupado;
import interacao_externa.AcoesArquivoExcel;
import interacao_externa.ExcelBinder;
import modelosDados.CelulaExcel;
import modelosDados.Demanda;
import modelosDados.FilaGEFIC;
import modelosDados.PacientePorEspecialidadeGEFIC;
import modelosDados.TempoDeEspera;
import modelosDados.UrgenciaFinalizadoAgrupado;
import tratamentoDeArquivos.Arquivo;
import tratamentoDeArquivos.Pasta;
import utils.Utils;

public class PacientePorEspecialidade 
{
	private String pastaBase;
	private String pastaBaseDadosGEFIC;
	private String ambiente;
	private MesesFormatados meses;
	private IdentificadoresPastasCompartilhadasCDIDRGEFIC diretoriosCDIDR;
	
	public PacientePorEspecialidade() 
	{
		meses = new MesesFormatados();
	}	
	
	public PacientePorEspecialidade(String pastaBase, String ambiente, boolean ehOPM)
	{
		this.pastaBase = pastaBase;
		this.ambiente = ambiente;
		
		meses = new MesesFormatados();
		
		diretoriosCDIDR = IdentificadoresPastasCompartilhadasCDIDRGEFIC.valueOf(ambiente.toUpperCase());
		
    	try {
    		
    		String documentos = Shell32Util.getFolderPath(ShlObj.CSIDL_MYDOCUMENTS);
			
			Reader reader = null;
			
			if(ambiente.equals("TESTE"))
			{
				//reader = new InputStreamReader(new FileInputStream(pastaBase + "\\Documents\\SIRESP\\parametros_pasta.csv"), StandardCharsets.ISO_8859_1);
				reader = new InputStreamReader(new FileInputStream(documentos + "\\SIRESP\\parametros_pasta.csv"), StandardCharsets.ISO_8859_1);
			}
			else if(ambiente.equals("PRODUCAO"))
			{
				reader = new InputStreamReader(new FileInputStream(documentos + "\\SIRESP\\parametros_pasta.csv"), StandardCharsets.ISO_8859_1);
				//reader = new InputStreamReader(new FileInputStream(pastaBase + "\\Documents\\SIRESP\\parametros_pasta.csv"), StandardCharsets.ISO_8859_1);
				//reader = new InputStreamReader(new FileInputStream("parametros_pasta.csv"), StandardCharsets.ISO_8859_1);
			}
				
			if(reader == null)
			{
				JOptionPane.showMessageDialog(null, "Não foi informado o ambiente da execução");
			}
			
			CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter(';').setQuote('"').setHeader().setSkipHeaderRecord(true).setDuplicateHeaderMode(DuplicateHeaderMode.ALLOW_ALL).build();
			
			HashMap<String, String> mapaDePastas = new HashMap<String, String>();
			
			Iterable<CSVRecord> registros = format.parse(reader);
			for(CSVRecord registro : registros)						
			{
				mapaDePastas.put(registro.get(0) + registro.get(1), registro.get(2));
			}
			
			if(mapaDePastas.containsKey(ambiente + IdentificadoresPastasCompartilhadasCDIDRGEFIC.REFERENCIA_PASTAS_MONITORAMENTO_GEFIC.getTextoIdentificador()))
				pastaBaseDadosGEFIC = pastaBase + "\\" + mapaDePastas.get(ambiente + IdentificadoresPastasCompartilhadasCDIDRGEFIC.REFERENCIA_PASTAS_MONITORAMENTO_GEFIC.getTextoIdentificador());
			else
			{
				JOptionPane.showMessageDialog(null, "Não foi identificada a localização da pasta Ambulatorial compartilhada");
			}
			
			//gerarFilasNominaisPorStatus("07/2026", "14/08/2026", IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_PROCEDIMENTO_REALIZADO.getTextoIdentificador(), false);
			
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			
			JOptionPane.showMessageDialog(null, "Erro ao encontrar o arquivos de parâmetros da pasta");
		}
	}
	
	public String gerarRelacaoPacientesPorEspecialidade(String competencia, String dataArquivo, boolean ehOPM)
	{
		String pastaTipoFila;
		
		if(ehOPM)
			pastaTipoFila = "OPM";
		else
			pastaTipoFila = "ELETIVAS";
		
		LocalDate inicioCompetencia = LocalDate.parse("01/" + competencia, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
		LocalDate finalCompetencia = inicioCompetencia.with(TemporalAdjusters.lastDayOfMonth());
		
		LocalDate dataDownload = LocalDate.parse(dataArquivo, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
		
		HashMap<String, ArrayList<PacientePorEspecialidadeGEFIC>> pacientesPorEstabelecimento = new HashMap<String, ArrayList<PacientePorEspecialidadeGEFIC>>();
		
		//consolidados urgência
    	ArrayList<PacientePorEspecialidadeGEFIC> pacientesPorEspecialidadeGEFIC = new ArrayList<PacientePorEspecialidadeGEFIC>();
    	
    	System.out.println(pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaArquivosBaixados());
    	
    	String caminhoArquivo = caminhoArquivoBaixado(LocalDate.parse(dataArquivo, DateTimeFormatter.ofPattern("dd/MM/yyyy")), ehOPM);
    	
    	AcoesArquivoExcel arquivoExcel = new AcoesArquivoExcel(caminhoArquivo, 0);
//    	arquivoExcel.abrirPlanilha(0, 0);
//    	String nomePlanilha = arquivoExcel.getNomePlanilhaDaPosicao(0);
//    	arquivoExcel.gravarDadosEmCelula(nomePlanilha, new ArrayList<CelulaExcel>(), false, false, 0, null);
    	
    	try (FileInputStream in = new FileInputStream(caminhoArquivo)) {
    		pacientesPorEspecialidadeGEFIC = ExcelBinder.readSheet(in, PacientePorEspecialidadeGEFIC.class, 0, ParametrosArquivoGEFICPacientePorEspecialidade.LINHA_INICIAL_ARQUIVO.getIndice() - 1, true);
        }
		catch(Exception e)
		{
			e.printStackTrace();
			return null;
			
		}
    	
    	Iterator<PacientePorEspecialidadeGEFIC> entradas = pacientesPorEspecialidadeGEFIC.iterator();
    	while(entradas.hasNext())
    	{
    		PacientePorEspecialidadeGEFIC entradaNaFila = entradas.next();
    		
   			try {
   				entradaNaFila.setTotalPacientesNumerico(Integer.parseInt(entradaNaFila.getTotalPacientes()));
			}catch(Exception e)
    		{
				entradaNaFila.setTotalPacientesNumerico(0);
    		}
    			
    	}
    	
    	Collections.sort(pacientesPorEspecialidadeGEFIC, Comparator
    		    .comparing(PacientePorEspecialidadeGEFIC::getEstabelecimento)
    		    .thenComparing(PacientePorEspecialidadeGEFIC::getTotalPacientesNumerico).reversed()
    		);	
    	
    	ArrayList<CelulaExcel> celulas = new ArrayList<CelulaExcel>();
    	int linhaArquivo = ParametrosArquivoGEFICFilasRelatorio.LINHA_INICIAL_ARQUIVO.getIndice();
    	
    	for(PacientePorEspecialidadeGEFIC entradaNaFila : pacientesPorEspecialidadeGEFIC)
    	{
    		System.out.println("Linha: " + entradaNaFila.getEspecialidade().trim() + "---" + entradaNaFila.getSubespecialidade().trim());
    		
    		if(!(entradaNaFila.getEspecialidade().trim().equals("") && entradaNaFila.getSubespecialidade().trim().equals("")))
    		{
    			if(pacientesPorEstabelecimento.containsKey(entradaNaFila.getEstabelecimento()))
	    		{
	    			ArrayList<PacientePorEspecialidadeGEFIC> filaDoEstabelecimento = pacientesPorEstabelecimento.get(entradaNaFila.getEstabelecimento());
	    			filaDoEstabelecimento.add(entradaNaFila);
	    		}
	    		else
	    		{
	    			ArrayList<PacientePorEspecialidadeGEFIC> filaDoEstabelecimento = new ArrayList<PacientePorEspecialidadeGEFIC>();
	    			filaDoEstabelecimento.add(entradaNaFila);
	    			
	    			pacientesPorEstabelecimento.put(entradaNaFila.getEstabelecimento(), filaDoEstabelecimento);
	    		}
	    		
	    		celulas.addAll(criarLinhaFilaNominal(entradaNaFila, linhaArquivo));
	    		linhaArquivo++;
    		}
    	}
    	
    	String pastaArquivoVazio = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaAutomatizacao();
    	Arquivo arquivo = new Arquivo(pastaArquivoVazio, diretoriosCDIDR.getArquivoPacientePorEspecialidadeVazio());
    	
    	String destinoArquivo = copiarArquivoVazioParaPastaFilas(arquivo, dataDownload, pastaTipoFila, null);
    	
    	arquivo = new Arquivo(destinoArquivo, diretoriosCDIDR.getArquivoPacientePorEspecialidadeVazio());
    	
    	String nome = diretoriosCDIDR.getNomeArquivoPacientesPorEspecialidade();
    	arquivo.renomear(nome);
    	
    	arquivoExcel = new AcoesArquivoExcel(arquivo.getCaminhoCompleto(), ParametrosArquivoGEFICPacientePorEspecialidade.LINHA_INICIAL_ARQUIVO.getIndice());
    	arquivoExcel.gravarDadosEmCelula(ParametrosArquivoGEFICPacientePorEspecialidade.NOME_PLANILHA.getDescricao(), celulas, true, false, ParametrosArquivoGEFICPacientePorEspecialidade.LINHA_INICIAL_ARQUIVO.getIndice(), null);
    	
    	for(String estabelecimento : pacientesPorEstabelecimento.keySet())
    	{
    		celulas = new ArrayList<CelulaExcel>();
        	linhaArquivo = ParametrosArquivoGEFICPacientePorEspecialidade.LINHA_INICIAL_ARQUIVO.getIndice();
        	
    		ArrayList<PacientePorEspecialidadeGEFIC> fila = pacientesPorEstabelecimento.get(estabelecimento);
    		
    		for(PacientePorEspecialidadeGEFIC entradaNaFila : fila)
        	{
        		celulas.addAll(criarLinhaFilaNominal(entradaNaFila, linhaArquivo));
        		
        		linhaArquivo++;
        	}
        	
        	pastaArquivoVazio = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaAutomatizacao();
        	arquivo = new Arquivo(pastaArquivoVazio, diretoriosCDIDR.getArquivoPacientePorEspecialidadeVazio());
        	
        	destinoArquivo = copiarArquivoVazioParaPastaFilas(arquivo, dataDownload, pastaTipoFila, estabelecimento);
        	
        	arquivo = new Arquivo(destinoArquivo, diretoriosCDIDR.getArquivoPacientePorEspecialidadeVazio());
        	
        	//nome = "Realizados - " + estabelecimento + ".xlsx";
        	nome = diretoriosCDIDR.getNomeArquivoPacientesPorEspecialidade();
        	arquivo.renomear(nome);
        	
        	arquivoExcel = new AcoesArquivoExcel(arquivo.getCaminhoCompleto(), ParametrosArquivoGEFICPacientePorEspecialidade.LINHA_INICIAL_ARQUIVO.getIndice());
        	arquivoExcel.gravarDadosEmCelula(ParametrosArquivoGEFICPacientePorEspecialidade.NOME_PLANILHA.getDescricao(), celulas, true, false, ParametrosArquivoGEFICPacientePorEspecialidade.LINHA_INICIAL_ARQUIVO.getIndice(), null);
    	}
		
		return "";
	}
	
	private String copiarArquivoVazioParaPastaFilas(Arquivo arquivo, LocalDate data, String pastaTipoArquivo, String estabelecimento)
	{
		String caminhoDaPasta = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getRelatoriosFechamento();
		caminhoDaPasta = caminhoDaPasta + "\\" + data.getYear();
		Pasta pasta = new Pasta(caminhoDaPasta, true);
		
		caminhoDaPasta = caminhoDaPasta + "\\" + meses.getMeses().get(data.getMonthValue() - 1).getMesNumero() + " - " + Utils.primeiraMaiuscula(meses.getMeses().get(data.getMonthValue() - 1).getMesDescricao()) + " de " + data.getYear();
		pasta = new Pasta(caminhoDaPasta, true);
		
		caminhoDaPasta = caminhoDaPasta + "\\" + data.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
		pasta = new Pasta(caminhoDaPasta, true);
		
		caminhoDaPasta = caminhoDaPasta + "\\" + pastaTipoArquivo;
		pasta = new Pasta(caminhoDaPasta, true);
		
		if(estabelecimento != null)
		{
			caminhoDaPasta = caminhoDaPasta + "\\" + estabelecimento;
			pasta = new Pasta(caminhoDaPasta, true);
		}
		
		arquivo.CopiarArquivo(caminhoDaPasta + "\\" + arquivo.getNomeDoArquivo());
		
		return caminhoDaPasta;
	}
	
	private ArrayList<CelulaExcel> criarLinhaFilaNominal(PacientePorEspecialidadeGEFIC entradaNaFila, int linha)
	{
		ArrayList<CelulaExcel> celulas = new ArrayList<CelulaExcel>();
		
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICPacientePorEspecialidade.INDICE_COLUNA_ESTABELECIMENTO.getIndice(), entradaNaFila.getEstabelecimento(), ParametrosArquivoGEFICPacientePorEspecialidade.INDICE_COLUNA_ESTABELECIMENTO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICPacientePorEspecialidade.INDICE_COLUNA_ESPECIALIDADE.getIndice(), entradaNaFila.getEspecialidade(), ParametrosArquivoGEFICPacientePorEspecialidade.INDICE_COLUNA_ESPECIALIDADE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICPacientePorEspecialidade.INDICE_COLUNA_SUBESPECIALIDADE.getIndice(), entradaNaFila.getSubespecialidade(), ParametrosArquivoGEFICPacientePorEspecialidade.INDICE_COLUNA_SUBESPECIALIDADE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICPacientePorEspecialidade.INDICE_COLUNA_TOTAL_PACIENTES.getIndice(), Integer.parseInt(entradaNaFila.getTotalPacientes()), ParametrosArquivoGEFICPacientePorEspecialidade.INDICE_COLUNA_TOTAL_PACIENTES.getTipo()));
		
		return celulas;
	}
	
	private String caminhoArquivoBaixado(LocalDate data, boolean ehOPM)
	{
		String nomeArquivo;
		
		nomeArquivo = data.getYear() + "\\" + meses.getMeses().get(data.getMonthValue() - 1).getMesNumero() + " - " + Utils.primeiraMaiuscula(meses.getMeses().get(data.getMonthValue() - 1).getMesDescricao()) + " de " + data.getYear() + "\\" + data.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
		
		if(ehOPM)
			nomeArquivo += "\\" + ParametrosArquivoGEFICFilas.NOME_ARQUIVO_PACIENTE_POR_ESPECIALIDADE_OPM.getDescricao().replace(ParametrosArquivoGEFICFilas.MASCARA_DATA_DOWNLOAD.getDescricao(), data.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
		else
			nomeArquivo += "\\" + ParametrosArquivoGEFICFilas.NOME_ARQUIVO_PACIENTE_POR_ESPECIALIDADE.getDescricao().replace(ParametrosArquivoGEFICFilas.MASCARA_DATA_DOWNLOAD.getDescricao(), data.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
		
		String caminhoArquivo = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaArquivosBaixados() + "\\" + nomeArquivo;
		
		return caminhoArquivo;
	}
	
}
