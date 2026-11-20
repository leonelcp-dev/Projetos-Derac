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
import dadosGerais.ParametrosArquivoUrgenciaPlanilhaFinalizadoAgrupado;
import interacao_externa.AcoesArquivoExcel;
import interacao_externa.ExcelBinder;
import modelosDados.CelulaExcel;
import modelosDados.Demanda;
import modelosDados.FilaGEFIC;
import modelosDados.TempoDeEspera;
import modelosDados.UrgenciaFinalizadoAgrupado;
import tratamentoDeArquivos.Arquivo;
import tratamentoDeArquivos.Pasta;
import utils.Utils;

public class FilasNominaisGEFIC 
{
	private String pastaBase;
	private String pastaBaseDadosGEFIC;
	private String ambiente;
	private MesesFormatados meses;
	private IdentificadoresPastasCompartilhadasCDIDRGEFIC diretoriosCDIDR;
	
	public FilasNominaisGEFIC() 
	{
		meses = new MesesFormatados();
	}	
	
	public FilasNominaisGEFIC(String pastaBase, String ambiente, boolean ehOPM)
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
	
	public String gerarFilasNominaisPorStatus(String competencia, String dataArquivo, String status, boolean ehOPM)
	{
		String pastaTipoFila;
		
		if(ehOPM)
			pastaTipoFila = "OPM";
		else
			pastaTipoFila = "ELETIVAS";
		
		LocalDate inicioCompetencia = LocalDate.parse("01/" + competencia, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
		LocalDate finalCompetencia = inicioCompetencia.with(TemporalAdjusters.lastDayOfMonth());
		
		LocalDate dataDownload = LocalDate.parse(dataArquivo, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
		
		HashMap<String, ArrayList<FilaGEFIC>> filaPorEstabelecimento = new HashMap<String, ArrayList<FilaGEFIC>>();
		HashMap<String, HashMap<String, TempoDeEspera>> temposDeEspera = new HashMap<String, HashMap<String,TempoDeEspera>>();
		
		//consolidados urgência
    	ArrayList<FilaGEFIC> filaGEFIC = new ArrayList<FilaGEFIC>();
    	
    	System.out.println(pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaArquivosBaixados());
    	
    	String caminhoArquivo = caminhoArquivoBaixado(LocalDate.parse(dataArquivo, DateTimeFormatter.ofPattern("dd/MM/yyyy")), ehOPM);
    	
    	AcoesArquivoExcel arquivoExcel = new AcoesArquivoExcel(caminhoArquivo, 0);
    	arquivoExcel.tentarRecuperarArquivo();
//    	arquivoExcel.abrirPlanilha(0, 0);
//    	String nomePlanilha = arquivoExcel.getNomePlanilhaDaPosicao(0);
//    	arquivoExcel.gravarDadosEmCelula(nomePlanilha, new ArrayList<CelulaExcel>(), false, false, 0, null);
    	
    	try (FileInputStream in = new FileInputStream(caminhoArquivo)) {
    		filaGEFIC = ExcelBinder.readSheet(in, FilaGEFIC.class, 0, ParametrosArquivoGEFICFilas.LINHA_INICIAL_ARQUIVO.getIndice() - 1, true);
        }
		catch(Exception e)
		{
			e.printStackTrace();
			return null;
			
		}
    	
    	Iterator<FilaGEFIC> entradasNaFila = filaGEFIC.iterator();
    	while(entradasNaFila.hasNext())
    	{
    		FilaGEFIC entradaNaFila = entradasNaFila.next();
    		
    		LocalDate dataSaidaDaFila = LocalDate.parse(entradaNaFila.getDatadesaida(), DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    		
    		if(dataSaidaDaFila.isBefore(inicioCompetencia) || dataSaidaDaFila.isAfter(finalCompetencia))
    			entradasNaFila.remove();
    		else
    		{
    			try {
    				entradaNaFila.setTempoEsperaNumerico(Integer.parseInt(entradaNaFila.getTempodeEspera()));
    			}catch(Exception e)
	    		{
    				LocalDate dataIndicacao = LocalDate.parse(entradaNaFila.getDataindicacao(), DateTimeFormatter.ofPattern(ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_DATA_INDICACAO.getFormato()));
    				LocalDate dataSaida = LocalDate.parse(entradaNaFila.getDatadesaida(), DateTimeFormatter.ofPattern(ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_DATA_SAIDA.getFormato()));
    				
    				entradaNaFila.setTempoEsperaNumerico((int)ChronoUnit.DAYS.between(dataIndicacao, dataSaida));
	    		}
    			
    			if(entradaNaFila.getTempomediodeEspera().trim().equals(""))
    			{
    				
    				if(temposDeEspera.containsKey(entradaNaFila.getEstabelecimento()))
    				{
    					HashMap<String, TempoDeEspera> temposDeEsperaUnidade = temposDeEspera.get(entradaNaFila.getEstabelecimento());
    					
    					if(temposDeEsperaUnidade.containsKey(entradaNaFila.getProcedimento()))
    					{
    						TempoDeEspera tempoDeEsperaProcedimento  = temposDeEsperaUnidade.get(entradaNaFila.getProcedimento());
    						
    						tempoDeEsperaProcedimento.incluirTempoDeEspera(entradaNaFila.getTempoEsperaNumerico());
    					}
    					else
    					{
    						TempoDeEspera tempoDeEsperaProcedimento = new TempoDeEspera();
    						
    						tempoDeEsperaProcedimento.incluirTempoDeEspera(entradaNaFila.getTempoEsperaNumerico());
    						
    						temposDeEsperaUnidade.put(entradaNaFila.getProcedimento(), tempoDeEsperaProcedimento);
    					}
    				}
    				else
    				{
    					TempoDeEspera tempoDeEsperaProcedimento = new TempoDeEspera();
						
						tempoDeEsperaProcedimento.incluirTempoDeEspera(entradaNaFila.getTempoEsperaNumerico());
						
						HashMap<String, TempoDeEspera> temposDeEsperaUnidade = new HashMap<String, TempoDeEspera>();
						temposDeEsperaUnidade.put(entradaNaFila.getProcedimento(), tempoDeEsperaProcedimento);
						
						temposDeEspera.put(entradaNaFila.getEstabelecimento(), temposDeEsperaUnidade);
    				}
    			}
    		}
    	}
    	
    	Collections.sort(filaGEFIC, Comparator
    		    .comparing(FilaGEFIC::getEspecialidade)
    		    .thenComparing(FilaGEFIC::getSubespecialidade)
    		    .thenComparing(FilaGEFIC::getProcedimento)
    		    .thenComparing(FilaGEFIC::getTempoEsperaNumerico).reversed()
    		);	
    	
    	ArrayList<CelulaExcel> celulas = new ArrayList<CelulaExcel>();
    	int linhaArquivo = ParametrosArquivoGEFICFilasRelatorio.LINHA_INICIAL_ARQUIVO.getIndice();
    	
    	for(FilaGEFIC entradaNaFila : filaGEFIC)
    	{
    		if(filaPorEstabelecimento.containsKey(entradaNaFila.getEstabelecimento()))
    		{
    			ArrayList<FilaGEFIC> filaDoEstabelecimento = filaPorEstabelecimento.get(entradaNaFila.getEstabelecimento());
    			filaDoEstabelecimento.add(entradaNaFila);
    		}
    		else
    		{
    			ArrayList<FilaGEFIC> filaDoEstabelecimento = new ArrayList<FilaGEFIC>();
    			filaDoEstabelecimento.add(entradaNaFila);
    			
    			filaPorEstabelecimento.put(entradaNaFila.getEstabelecimento(), filaDoEstabelecimento);
    		}
    		
    		TempoDeEspera tempoDeEsperaCalculado = null;
    		
    		if(temposDeEspera.containsKey(entradaNaFila.getEstabelecimento()))
    			if(temposDeEspera.get(entradaNaFila.getEstabelecimento()).containsKey(entradaNaFila.getProcedimento()))
    				tempoDeEsperaCalculado = temposDeEspera.get(entradaNaFila.getEstabelecimento()).get(entradaNaFila.getProcedimento());
    		
    		celulas.addAll(criarLinhaFilaNominal(entradaNaFila, linhaArquivo, tempoDeEsperaCalculado));
    		
    		linhaArquivo++;
    	}
    	
    	String pastaArquivoVazio = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaAutomatizacao();
    	Arquivo arquivo = new Arquivo(pastaArquivoVazio, diretoriosCDIDR.getArquivoFilaNominalVazio());
    	
    	String destinoArquivo = copiarArquivoVazioParaPastaFilas(arquivo, dataDownload, pastaTipoFila, null);
    	
    	arquivo = new Arquivo(destinoArquivo, diretoriosCDIDR.getArquivoFilaNominalVazio());
    	
    	String nome = diretoriosCDIDR.getNomeArquivoGEFICRealizados();
    	arquivo.renomear(nome);
    	
    	arquivoExcel = new AcoesArquivoExcel(arquivo.getCaminhoCompleto(), ParametrosArquivoGEFICFilasRelatorio.LINHA_INICIAL_ARQUIVO.getIndice());
    	arquivoExcel.gravarDadosEmCelula(ParametrosArquivoGEFICFilasRelatorio.NOME_PLANILHA.getDescricao(), celulas, true, false, ParametrosArquivoGEFICFilasRelatorio.LINHA_INICIAL_ARQUIVO.getIndice(), null);
    	
    	for(String estabelecimento : filaPorEstabelecimento.keySet())
    	{
    		celulas = new ArrayList<CelulaExcel>();
        	linhaArquivo = ParametrosArquivoGEFICFilasRelatorio.LINHA_INICIAL_ARQUIVO.getIndice();
        	
    		ArrayList<FilaGEFIC> fila = filaPorEstabelecimento.get(estabelecimento);
    		
    		for(FilaGEFIC entradaNaFila : fila)
        	{
    			TempoDeEspera tempoDeEsperaCalculado = null;
        		
        		if(temposDeEspera.containsKey(entradaNaFila.getEstabelecimento()))
        			if(temposDeEspera.get(entradaNaFila.getEstabelecimento()).containsKey(entradaNaFila.getProcedimento()))
        				tempoDeEsperaCalculado = temposDeEspera.get(entradaNaFila.getEstabelecimento()).get(entradaNaFila.getProcedimento());
    			
        		celulas.addAll(criarLinhaFilaNominal(entradaNaFila, linhaArquivo, tempoDeEsperaCalculado));
        		
        		linhaArquivo++;
        	}
        	
        	pastaArquivoVazio = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaAutomatizacao();
        	arquivo = new Arquivo(pastaArquivoVazio, diretoriosCDIDR.getArquivoFilaNominalVazio());
        	
        	destinoArquivo = copiarArquivoVazioParaPastaFilas(arquivo, dataDownload, pastaTipoFila, estabelecimento);
        	
        	arquivo = new Arquivo(destinoArquivo, diretoriosCDIDR.getArquivoFilaNominalVazio());
        	
        	//nome = "Realizados - " + estabelecimento + ".xlsx";
        	nome = diretoriosCDIDR.getNomeArquivoGEFICRealizados();
        	arquivo.renomear(nome);
        	
        	arquivoExcel = new AcoesArquivoExcel(arquivo.getCaminhoCompleto(), ParametrosArquivoGEFICFilasRelatorio.LINHA_INICIAL_ARQUIVO.getIndice());
        	arquivoExcel.gravarDadosEmCelula(ParametrosArquivoGEFICFilasRelatorio.NOME_PLANILHA.getDescricao(), celulas, true, false, ParametrosArquivoGEFICFilasRelatorio.LINHA_INICIAL_ARQUIVO.getIndice(), null);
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
	
	private ArrayList<CelulaExcel> criarLinhaFilaNominal(FilaGEFIC entradaNaFila, int linha, TempoDeEspera tempoDeEsperaCalculado)
	{
		ArrayList<CelulaExcel> celulas = new ArrayList<CelulaExcel>();
		
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_INICIAIS_USUARIO.getIndice(), Utils.somenteIniciais(entradaNaFila.getPaciente()), ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_INICIAIS_USUARIO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_PACIENTE.getIndice(), entradaNaFila.getPaciente(), ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_PACIENTE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_IDADE.getIndice(), entradaNaFila.getIdade(), ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_IDADE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_PRIODIZACAO.getIndice(), entradaNaFila.getPriorizacao(), ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_PRIODIZACAO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_ESPECIALIDADE.getIndice(), entradaNaFila.getEspecialidade(), ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_ESPECIALIDADE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_SUBESPECIALIDADE.getIndice(), entradaNaFila.getSubespecialidade(), ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_SUBESPECIALIDADE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_PROCEDIMENTO.getIndice(),entradaNaFila.getProcedimento(), ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_PROCEDIMENTO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_CID.getIndice(), entradaNaFila.getCID(), ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_CID.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_DATA_INDICACAO.getIndice(), LocalDate.parse(entradaNaFila.getDataindicacao(), DateTimeFormatter.ofPattern(ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_DATA_INDICACAO.getFormato())), ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_DATA_INDICACAO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_DATA_INSERCAO.getIndice(), LocalDate.parse(entradaNaFila.getDatadeinsercao(), DateTimeFormatter.ofPattern(ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_DATA_INSERCAO.getFormato())), ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_DATA_INSERCAO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_DATA_EXECUCAO.getIndice(), LocalDate.parse(entradaNaFila.getDatadeexecucao(), DateTimeFormatter.ofPattern(ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_DATA_EXECUCAO.getFormato())), ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_DATA_EXECUCAO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_DATA_SAIDA.getIndice(), LocalDate.parse(entradaNaFila.getDatadesaida(), DateTimeFormatter.ofPattern(ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_DATA_SAIDA.getFormato())), ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_DATA_SAIDA.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_ESTABELECIMENTO.getIndice(), entradaNaFila.getEstabelecimento(), ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_ESTABELECIMENTO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_SITUACAO.getIndice(), entradaNaFila.getSituacao(), ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_SITUACAO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_CIDADE.getIndice(), entradaNaFila.getCidade(), ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_CIDADE.getTipo()));
		
		if(entradaNaFila.getSituacao().equals(IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_PROCEDIMENTO_REALIZADO.getTextoIdentificador().toUpperCase()))
		{
			if(entradaNaFila.getDatadesaida().equals("") || entradaNaFila.getDataindicacao().equals(""))
				celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_TEMPO_ESPERA.getIndice(), "", "String"));
			else
			{
				LocalDate dataIndicacao = LocalDate.parse(entradaNaFila.getDataindicacao(), DateTimeFormatter.ofPattern(ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_DATA_INDICACAO.getFormato()));
				LocalDate dataSaida = LocalDate.parse(entradaNaFila.getDatadesaida(), DateTimeFormatter.ofPattern(ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_DATA_SAIDA.getFormato()));
				
				int tempoDeEspera = (int)ChronoUnit.DAYS.between(dataIndicacao, dataSaida);
				celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_TEMPO_ESPERA.getIndice(), tempoDeEspera, ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_TEMPO_ESPERA.getTipo()));
			}
		}
		else
		{
			if(entradaNaFila.getTempodeEspera().equals(""))
				celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_TEMPO_ESPERA.getIndice(), "", "String"));
			else
				celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_TEMPO_ESPERA.getIndice(), Integer.parseInt(entradaNaFila.getTempodeEspera()), ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_TEMPO_ESPERA.getTipo()));
		}
		
		if(entradaNaFila.getTempomediodeEspera().equals(""))
		{
			if(tempoDeEsperaCalculado == null)
				celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_TEMPO_MEDIO_ESPERA.getIndice(), "", "String"));
			else
				celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_TEMPO_MEDIO_ESPERA.getIndice(), tempoDeEsperaCalculado.getTempoMedio(), ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_TEMPO_MEDIO_ESPERA.getTipo()));
		}
		else
			celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_TEMPO_MEDIO_ESPERA.getIndice(), Integer.parseInt(entradaNaFila.getTempomediodeEspera()), ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_TEMPO_MEDIO_ESPERA.getTipo()));
		
		if(entradaNaFila.getTempomaximodeEspera().equals(""))
		{
			if(tempoDeEsperaCalculado == null)
				celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_TEMPO_MAXIMO_ESPERA.getIndice(), "", "String"));
			else
				celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_TEMPO_MAXIMO_ESPERA.getIndice(), tempoDeEsperaCalculado.getMaximoTempo(), ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_TEMPO_MAXIMO_ESPERA.getTipo()));
		}
		else
			celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_TEMPO_MAXIMO_ESPERA.getIndice(), Integer.parseInt(entradaNaFila.getTempomaximodeEspera()), ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_TEMPO_MAXIMO_ESPERA.getTipo()));
		
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_OBSERVACOES.getIndice(), entradaNaFila.getObservacoes(), ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_OBSERVACOES.getTipo()));
		
		return celulas;
	}
	
	private String caminhoArquivoBaixado(LocalDate data, boolean ehOPM)
	{
		String nomeArquivo;
		
		nomeArquivo = data.getYear() + "\\" + meses.getMeses().get(data.getMonthValue() - 1).getMesNumero() + " - " + Utils.primeiraMaiuscula(meses.getMeses().get(data.getMonthValue() - 1).getMesDescricao()) + " de " + data.getYear() + "\\" + data.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
		
		if(ehOPM)
			nomeArquivo += "\\" + ParametrosArquivoGEFICFilas.NOME_ARQUIVO_FILA_OPM.getDescricao().replace(ParametrosArquivoGEFICFilas.MASCARA_DATA_DOWNLOAD.getDescricao(), data.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))).replace(ParametrosArquivoGEFICFilas.MASCARA_STATUS.getDescricao(), IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_ENTREGA_REALIZADA.getTextoIdentificador());
		else
			nomeArquivo += "\\" + ParametrosArquivoGEFICFilas.NOME_ARQUIVO_FILA_GERAL.getDescricao().replace(ParametrosArquivoGEFICFilas.MASCARA_DATA_DOWNLOAD.getDescricao(), data.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))).replace(ParametrosArquivoGEFICFilas.MASCARA_STATUS.getDescricao(), IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_PROCEDIMENTO_REALIZADO.getTextoIdentificador());
		
		String caminhoArquivo = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaArquivosBaixados() + "\\" + nomeArquivo;
		
		return caminhoArquivo;
	}
	
}
