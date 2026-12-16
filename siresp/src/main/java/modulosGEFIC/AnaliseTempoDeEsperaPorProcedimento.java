package modulosGEFIC;

import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjuster;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Optional;

import javax.swing.JOptionPane;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVRecord;
import org.apache.commons.csv.DuplicateHeaderMode;

import com.sun.jna.platform.win32.Shell32Util;
import com.sun.jna.platform.win32.ShlObj;

import dadosGerais.IdentificadoresPaginaWebGEFIC;
import dadosGerais.IdentificadoresPastasCompartilhadasCDIDRGEFIC;
import dadosGerais.MesesFormatados;
import dadosGerais.ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento;
import dadosGerais.ParametrosArquivoGEFICFilas;
import dadosGerais.ParametrosArquivoGEFICFilasRelatorio;
import dadosGerais.ParametrosArquivoGEFICPacientePorEspecialidade;
import dadosGerais.ParametrosArquivoGEFICTempoDeEsperaPorProcedimento;
import dadosGerais.ParametrosArquivoUrgenciaPlanilhaFinalizadoAgrupado;
import interacao_externa.AcoesArquivoExcel;
import interacao_externa.ExcelBinder;
import modelosDados.CelulaExcel;
import modelosDados.CirurgiaRealizadaGEFIC;
import modelosDados.Demanda;
import modelosDados.EntidadeGEFIC;
import modelosDados.FilaGEFIC;
import modelosDados.PacientePorEspecialidadeGEFIC;
import modelosDados.TempoDeEspera;
import modelosDados.TempoDeEsperaPorProcedimentoGEFIC;
import modelosDados.UrgenciaFinalizadoAgrupado;
import tratamentoDeArquivos.Arquivo;
import tratamentoDeArquivos.Pasta;
import utils.Utils;

public class AnaliseTempoDeEsperaPorProcedimento 
{
	private String pastaBase;
	private String pastaBaseDadosGEFIC;
	private String ambiente;
	private MesesFormatados meses;
	private IdentificadoresPastasCompartilhadasCDIDRGEFIC diretoriosCDIDR;
	
	public AnaliseTempoDeEsperaPorProcedimento() 
	{
		meses = new MesesFormatados();
	}	
	
	public AnaliseTempoDeEsperaPorProcedimento(String pastaBase, String ambiente, boolean ehOPM)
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
	
	private String ultimaPastaValidaDoMes(String pastaMes)
	{
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		
		Optional<Path> ultimaPasta;
		
		try
		{
			
			System.out.println(pastaMes);
			Path pasta = Paths.get(pastaMes);
	
			ultimaPasta = Files.list(pasta)
			        .filter(Files::isDirectory)
			        .filter(path -> {
			            try {
			                LocalDate.parse(path.getFileName().toString(), formatter);
			                return true;
			            } catch (DateTimeParseException e) {
			                return false;
			            }
			        })
			        .max(Comparator.comparing(path ->
			                LocalDate.parse(path.getFileName().toString(), formatter)));
		}
		catch (Exception e) {
			return "";
		}
		
		if(ultimaPasta == null)
			return "";
		
		return ultimaPasta.get().getFileName().toString();
	}
	
	private String recuperarPastaDaCompetenciaAnterior(String dataArquivo)
	{
		LocalDate dataProcessamento = LocalDate.parse(dataArquivo, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
		LocalDate dataCompetenciaAnterior = dataProcessamento.minusMonths(1);
		
		String caminhoPasta = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getRelatoriosFechamento() + "\\" + dataCompetenciaAnterior.getYear() + "\\" + meses.getMeses().get(dataCompetenciaAnterior.getMonthValue() - 1).getMesNumero() + " - " + Utils.primeiraMaiuscula(meses.getMeses().get(dataCompetenciaAnterior.getMonthValue() - 1).getMesDescricao()) + " de " + dataCompetenciaAnterior.getYear();
		String caminhoPastaMesAnterior = ultimaPastaValidaDoMes(caminhoPasta);
		
		if(caminhoPastaMesAnterior.equals(""))
			return "";
			
		return caminhoPasta + "\\" + caminhoPastaMesAnterior;
	}
	
	public String gerarAnaliseRelacaoTempoDeEsperaPorProcedimento(String competencia, String dataArquivo, boolean ehOPM)
	{		
		LocalDate dataProcessamento = LocalDate.parse(dataArquivo, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
		String caminhoPasta = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getRelatoriosFechamento() + "\\" + dataProcessamento.getYear() + "\\" + meses.getMeses().get(dataProcessamento.getMonthValue() - 1).getMesNumero() + " - " + Utils.primeiraMaiuscula(meses.getMeses().get(dataProcessamento.getMonthValue() - 1).getMesDescricao()) + " de " + dataProcessamento.getYear();

		String caminhoPastaMesAnterior = recuperarPastaDaCompetenciaAnterior(dataArquivo);
		caminhoPasta += "\\" + dataProcessamento.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
		
		String pastaTipoFila = "";
		
		if(!caminhoPastaMesAnterior.equals(""))
		{
			HashMap<String, String> deParaNomesEntidades = new HashMap<String, String>();
			HashMap<String, String> deParaSiglasEntidades = new HashMap<String, String>();   
			
			ArrayList<EntidadeGEFIC> entidades = new ArrayList<EntidadeGEFIC>();
			
			try {
				Reader reader = new InputStreamReader(new FileInputStream(pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getArquivoEntidades()), StandardCharsets.ISO_8859_1);

				String tipoUnidade;
				if(ehOPM)
				{
					tipoUnidade = IdentificadoresPastasCompartilhadasCDIDRGEFIC.TEXTO_IDENTIFICADOR_OPM.getTextoIdentificador();
					pastaTipoFila = "OPM";
				}
				else
				{
					tipoUnidade = IdentificadoresPastasCompartilhadasCDIDRGEFIC.TEXTO_IDENTIFICADOR_CIRURGIA_ELETIVA.getTextoIdentificador();
					pastaTipoFila = "ELETIVAS";
				}

				CSVFormat format = CSVFormat.DEFAULT.builder().setDelimiter(';').setQuote('"').setHeader().setSkipHeaderRecord(true).setDuplicateHeaderMode(DuplicateHeaderMode.ALLOW_ALL).build();
				
				Iterable<CSVRecord> registros = format.parse(reader);
				
				entidades = new ArrayList<EntidadeGEFIC>();

				for(CSVRecord registro : registros)						
				{
					if(registro.get(2).equals(tipoUnidade))
					{
						EntidadeGEFIC entidade = new EntidadeGEFIC(registro.get(0), registro.get(1), registro.get(2));
						deParaNomesEntidades.put(registro.get(1).toUpperCase(), registro.get(0).toUpperCase());
						deParaSiglasEntidades.put(registro.get(0).toUpperCase(), registro.get(1));
						entidades.add(entidade);
					}
				}
				reader.close();
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

			caminhoPasta += "\\" + pastaTipoFila;
			caminhoPastaMesAnterior += "\\" + pastaTipoFila;
			
			System.out.println(caminhoPasta);
			System.out.println(caminhoPastaMesAnterior);
			
			for(EntidadeGEFIC entidade : entidades)
			{
				String arquivoCirurgiasRealizadasAtual = caminhoPasta + "\\" + entidade.getNomeGEFIC() + "\\" + diretoriosCDIDR.getNomeArquivoGEFICRealizados();
				String arquivoTemposDeEsperaAtual = caminhoPasta + "\\" + entidade.getNomeGEFIC() + "\\" + diretoriosCDIDR.getNomeArquivoTemposDeEsperaPorProcedimento();
				String arquivoTemposDeEsperaAnterior = caminhoPastaMesAnterior + "\\" + entidade.getNomeGEFIC() + "\\" + diretoriosCDIDR.getNomeArquivoTemposDeEsperaPorProcedimento();
	
				//consumindo dados de tempo de espera atual
				HashMap<String, TempoDeEsperaPorProcedimentoGEFIC> temposDeEsperaAtual = new HashMap<String, TempoDeEsperaPorProcedimentoGEFIC>();
				ArrayList<TempoDeEsperaPorProcedimentoGEFIC> temposEsperaProcedimentoGEFIC = new ArrayList<TempoDeEsperaPorProcedimentoGEFIC>();	
				
				Path arquivoCirurgiaAtual = Path.of(arquivoCirurgiasRealizadasAtual);				
				Path arquivoTempoAtual = Path.of(arquivoTemposDeEsperaAtual);
				Path arquivoTempoAnterior = Path.of(arquivoTemposDeEsperaAnterior);
				
				if(Files.exists(arquivoTempoAnterior))
				{
					if(Files.exists(arquivoTempoAtual))
					{
				    	try (FileInputStream in = new FileInputStream(arquivoTemposDeEsperaAtual)) {
				    		temposEsperaProcedimentoGEFIC = ExcelBinder.readSheet(in, TempoDeEsperaPorProcedimentoGEFIC.class, 0, ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.LINHA_INICIAL_ARQUIVO.getIndice() - 1, true);
				        }
						catch(Exception e)
						{
							e.printStackTrace();
							return null;
							
						}
					}
					else
						temposEsperaProcedimentoGEFIC = new ArrayList<TempoDeEsperaPorProcedimentoGEFIC>();
			    	
			    	for(TempoDeEsperaPorProcedimentoGEFIC entradaNaFila : temposEsperaProcedimentoGEFIC)
			    	{
			    		try {
			   				entradaNaFila.setTempoMedioDeEspera(Integer.parseInt(entradaNaFila.getTempoMedioEspera()));
						}catch(Exception e)
			    		{
							entradaNaFila.setTempoMedioDeEspera(0);
			    		}
			    		
			    		try {
			   				entradaNaFila.setTempoMaximoDeEspera(Integer.parseInt(entradaNaFila.getTempoMaximoEspera()));
						}catch(Exception e)
			    		{
							entradaNaFila.setTempoMaximoDeEspera(0);
			    		}
			    		
			    		try {
			   				entradaNaFila.setPacientesNaFila(Integer.parseInt(entradaNaFila.getQuantidadePacientes()));
						}catch(Exception e)
			    		{
							entradaNaFila.setPacientesNaFila(0);
			    		}
	
			    		temposDeEsperaAtual.put(entradaNaFila.getProcedimento(), entradaNaFila);
			    	}
			    	
			    	//consumindo os dados de tempo de espera da competência anterior
			    	ArrayList<TempoDeEsperaPorProcedimentoGEFIC> temposEsperaProcedimentoAnterior = new ArrayList<TempoDeEsperaPorProcedimentoGEFIC>();
			    	if(Files.exists(arquivoTempoAnterior))
					{    	
				    	try (FileInputStream in = new FileInputStream(arquivoTemposDeEsperaAnterior)) {
				    		temposEsperaProcedimentoAnterior = ExcelBinder.readSheet(in, TempoDeEsperaPorProcedimentoGEFIC.class, 0, ParametrosArquivoGEFICTempoDeEsperaPorProcedimento.LINHA_INICIAL_ARQUIVO.getIndice() - 1, true);
				        }
						catch(Exception e)
						{
							e.printStackTrace();
							return null;
							
						}
					}
			    	else
			    		temposEsperaProcedimentoAnterior = new ArrayList<TempoDeEsperaPorProcedimentoGEFIC>();
			    		
			    	
			    	//consumindo as cirurgias realizadas atuais
			    	ArrayList<CirurgiaRealizadaGEFIC> cirurgiasRealizadas = new ArrayList<CirurgiaRealizadaGEFIC>();	
			    	if(Files.exists(arquivoCirurgiaAtual))
					{  
				    	try (FileInputStream in = new FileInputStream(arquivoCirurgiasRealizadasAtual)) {
				    		cirurgiasRealizadas = ExcelBinder.readSheet(in, CirurgiaRealizadaGEFIC.class, 0, ParametrosArquivoGEFICFilasRelatorio.LINHA_INICIAL_ARQUIVO.getIndice() - 1, true);
				        }
						catch(Exception e)
						{
							e.printStackTrace();
							return null;
							
						}
					}
			    	else
			    		cirurgiasRealizadas = new ArrayList<CirurgiaRealizadaGEFIC>();
			    	
			    	//consolidando os dados de procedimentos em sequencia da competência anterior com as cirurgias realizadas atuais
		    	
			    	for(CirurgiaRealizadaGEFIC cirurgiaRealizada : cirurgiasRealizadas)
			    	{
			    		if(temposDeEsperaAtual.containsKey(cirurgiaRealizada.getProcedimento())) 
			    		{
			    			TempoDeEsperaPorProcedimentoGEFIC tempoDoProcedimento = temposDeEsperaAtual.get(cirurgiaRealizada.getProcedimento());
			    			
			    			tempoDoProcedimento.incrementarProcedimentosRealizados();
			    			
			    			int tempoDeEspera = Integer.parseInt(cirurgiaRealizada.getTempoDeEspera());
			    			
			    			if(tempoDeEspera >= tempoDoProcedimento.getTempoMedioDeEspera())
			    				tempoDoProcedimento.incrementarProcedimentosRealizadosNoTempoDeEspera();
			    		}
			    	}
	
			    	
			    	int quantidadeMaximaDeAnalise = ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.QUANTIDADE_MAXIMA_ANALISE.getIndice();
			    	int quantidadeAnalisada = 1;
			    	
			    	ArrayList<CelulaExcel> celulasPlanilhaAnalise = new ArrayList<CelulaExcel>();
			    	ArrayList<CelulaExcel> celulasPlanilhaCirurgiasRealizadas = new ArrayList<CelulaExcel>();
			    	ArrayList<CelulaExcel> celulasPlanilhaCirurgiasNaoRealizadas = new ArrayList<CelulaExcel>();
			    	ArrayList<CelulaExcel> celulasPlanilhaComplementos = new ArrayList<CelulaExcel>();
			    	
			    	int linhaPlanilhaAnalise = ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.LINHA_INICIAL_PLANILHA_ANALISE.getIndice();
			    	int linhaPlanilhaCirurgiasRealizadas = ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.LINHA_INICIAL_PLANILHA_CIRURGIAS_REALIZADAS.getIndice();
			    	int linhaPlanilhaCirurgiasNaoRealizadas = ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.LINHA_INICIAL_PLANILHA_CIRURGIAS_NAO_REALIZADAS.getIndice();
			    	
			    	int qtdeCirurgiasRealizadasNoTempo = 0;
			    	int qtdeProcedimentosComCirurgiasRealizadasNoTempo = 0;
			    	int qtdeProcedimentosSemCirurgiasRealizadasNoTempo = 0;
			    	int qtdeProcedimentosComCirurgiasRealizadas = 0;
			    	int qtdeProcedimentosComReducaoDeTempoMedio = 0;
			    	int qtdeProcedimentosComReducaoDeTempoMaximo = 0;
			    	
			    	for(TempoDeEsperaPorProcedimentoGEFIC entradaNaFila : temposEsperaProcedimentoAnterior)
			    	{
			    		entradaNaFila.setTempoMedioDeEspera(Integer.parseInt(entradaNaFila.getTempoMedioEspera()));
			    		entradaNaFila.setTempoMaximoDeEspera(Integer.parseInt(entradaNaFila.getTempoMaximoEspera()));
			    		
			    		if(temposDeEsperaAtual.containsKey(entradaNaFila.getProcedimento()))
			    		{
			    			TempoDeEsperaPorProcedimentoGEFIC tempoDoProcedimento = temposDeEsperaAtual.get(entradaNaFila.getProcedimento());
			    			tempoDoProcedimento.setUtilizadoNaComparacao(true);
	
			    			//System.out.println("anterior: " + entradaNaFila.getTempoMedioDeEspera() + " atual " + tempoDoProcedimento.getTempoMedioDeEspera());
			    			
			    			if(entradaNaFila.getTempoMedioDeEspera() > tempoDoProcedimento.getTempoMedioDeEspera())
			    			{
			    				entradaNaFila.setSituacaoTempoMedioDeEspera(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.TEXTO_DIMINUIU.getDescricao());
			    				if(quantidadeAnalisada <= quantidadeMaximaDeAnalise)
				    			{
			    					qtdeProcedimentosComReducaoDeTempoMedio++;
				    			}
			    			}
			    			else if(entradaNaFila.getTempoMedioDeEspera() < tempoDoProcedimento.getTempoMedioDeEspera())
			    				entradaNaFila.setSituacaoTempoMedioDeEspera(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.TEXTO_AUMENTOU.getDescricao());
			    			else
			    				entradaNaFila.setSituacaoTempoMedioDeEspera(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.TEXTO_MANTEVE.getDescricao());
			    			
			    			if(entradaNaFila.getTempoMaximoDeEspera() > tempoDoProcedimento.getTempoMaximoDeEspera())
			    			{
			    				entradaNaFila.setSituacaoTempoMaximoDeEspera(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.TEXTO_DIMINUIU.getDescricao());
			    				if(quantidadeAnalisada <= quantidadeMaximaDeAnalise)
				    			{
			    					qtdeProcedimentosComReducaoDeTempoMaximo++;
				    			}
			    			}
			    			else if(entradaNaFila.getTempoMaximoDeEspera() < tempoDoProcedimento.getTempoMaximoDeEspera())
			    				entradaNaFila.setSituacaoTempoMaximoDeEspera(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.TEXTO_AUMENTOU.getDescricao());
			    			else
			    				entradaNaFila.setSituacaoTempoMedioDeEspera(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.TEXTO_MANTEVE.getDescricao());
			    			
			    			entradaNaFila.setProcedimentosRealizados(tempoDoProcedimento.getProcedimentosRealizados());
			    			entradaNaFila.setRealizadosPorTempoDeEspera(tempoDoProcedimento.getRealizadosPorTempoDeEspera());
			    			entradaNaFila.setPacientesNaFila(tempoDoProcedimento.getPacientesNaFila());
			    			entradaNaFila.setTempoMedioDeEspera(tempoDoProcedimento.getTempoMedioDeEspera());
			    			entradaNaFila.setTempoMaximoDeEspera(tempoDoProcedimento.getTempoMaximoDeEspera());
		    			
	
			    			if(entradaNaFila.getProcedimentosRealizados() == 0)
			    			{
				    			if(quantidadeAnalisada <= quantidadeMaximaDeAnalise)
				    			{
				    				celulasPlanilhaCirurgiasNaoRealizadas.addAll(criarLinhaCirurgiaNaoRealizada(entradaNaFila, linhaPlanilhaCirurgiasNaoRealizadas, ehOPM));
				    				qtdeProcedimentosSemCirurgiasRealizadasNoTempo++;
			    				
				    				linhaPlanilhaCirurgiasNaoRealizadas++;
				    			}
			    			}
			    			

			    			if(entradaNaFila.getProcedimentosRealizados() > 0)
			    			{
			    				if(quantidadeAnalisada <= quantidadeMaximaDeAnalise)
				    			{
			    					celulasPlanilhaCirurgiasRealizadas.addAll(criarLinhaCirurgiaRealizada(entradaNaFila, linhaPlanilhaCirurgiasRealizadas, ehOPM));
			    					qtdeProcedimentosComCirurgiasRealizadas += entradaNaFila.getProcedimentosRealizados();
			    					
			    					linhaPlanilhaCirurgiasRealizadas++;
				    			}
			    			}
			    			
			    			if(entradaNaFila.getRealizadosPorTempoDeEspera() > 0)
			    				qtdeProcedimentosComCirurgiasRealizadasNoTempo += entradaNaFila.getRealizadosPorTempoDeEspera();
			    		}
			    		else
			    		{
			    			entradaNaFila.setRealizadosPorTempoDeEspera(0);
			    			entradaNaFila.setProcedimentosRealizados(0);
			    			entradaNaFila.setPacientesNaFila(0);
			    			entradaNaFila.setTempoMedioDeEspera(0);
			    			entradaNaFila.setTempoMaximoDeEspera(0);
			    			entradaNaFila.setSituacaoTempoMedioDeEspera("-");
			    			entradaNaFila.setSituacaoTempoMaximoDeEspera("-");
			    		}
			    		
			    		celulasPlanilhaAnalise.addAll(criarLinhaFilaNominal(entradaNaFila, linhaPlanilhaAnalise));
			    		
			    		linhaPlanilhaAnalise++;
			    		quantidadeAnalisada++;
			    	}
			    	
			    	for(String chave : temposDeEsperaAtual.keySet())
			    	{
			    		TempoDeEsperaPorProcedimentoGEFIC tempoDoProcedimento = temposDeEsperaAtual.get(chave);
			    		
			    		if(!tempoDoProcedimento.isUtilizadoNaComparacao())
			    		{
			    			tempoDoProcedimento.setSituacaoTempoMedioDeEspera("-");
			    			tempoDoProcedimento.setSituacaoTempoMaximoDeEspera("-");
			    			
			    			if(tempoDoProcedimento.getRealizadosPorTempoDeEspera() > 0)
			    			{
			    				qtdeProcedimentosComCirurgiasRealizadasNoTempo += tempoDoProcedimento.getProcedimentosRealizados();
			    			}
			    			
			    			celulasPlanilhaAnalise.addAll(criarLinhaFilaNominal(tempoDoProcedimento, linhaPlanilhaAnalise));
			    			linhaPlanilhaAnalise++;
			    		}
			    	}
			    	
			    	celulasPlanilhaCirurgiasNaoRealizadas.addAll(criarCabecalhoCirurgiaNaoRealizada(qtdeProcedimentosSemCirurgiasRealizadasNoTempo, ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.LINHA_INICIAL_PLANILHA_CIRURGIAS_NAO_REALIZADAS.getIndice() - 1, ehOPM));
			    	celulasPlanilhaCirurgiasRealizadas.addAll(criarCabecalhoCirurgiaRealizada(cirurgiasRealizadas.size(), qtdeProcedimentosComCirurgiasRealizadas, ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.LINHA_INICIAL_PLANILHA_CIRURGIAS_REALIZADAS.getIndice() - 1, ehOPM));
			    	celulasPlanilhaComplementos.addAll(criarLinhaTemposDeEspera(dataProcessamento, Math.min(quantidadeAnalisada, quantidadeMaximaDeAnalise), qtdeProcedimentosComReducaoDeTempoMedio, qtdeProcedimentosComReducaoDeTempoMaximo));
			    	celulasPlanilhaComplementos.addAll(criarLinhaConclusao(cirurgiasRealizadas.size(), qtdeProcedimentosComCirurgiasRealizadasNoTempo, ehOPM, entidade.getNomeGEFIC()));
			    	
			    	String pastaArquivoVazio = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaAutomatizacao();
			    	Arquivo arquivo = new Arquivo(pastaArquivoVazio, diretoriosCDIDR.getArquivoAnaliseTempoDeEsperaPorProcedimentoVazio());
			    	
			    	String destinoArquivo = copiarArquivoVazioParaPastaFilas(arquivo, dataProcessamento, pastaTipoFila, entidade.getNomeGEFIC());
			    	
			    	arquivo = new Arquivo(destinoArquivo, diretoriosCDIDR.getArquivoAnaliseTempoDeEsperaPorProcedimentoVazio());
			    	
			    	String nome = diretoriosCDIDR.getNomeArquivoAnaliseTemposDeEsperaPorProcedimentoString();
			    	arquivo.renomear(nome);
			    	
			    	AcoesArquivoExcel arquivoExcel = new AcoesArquivoExcel(arquivo.getCaminhoCompleto(), ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.LINHA_INICIAL_PLANILHA_ANALISE.getIndice());
			    	arquivoExcel.gravarDadosEmCelula(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.NOME_PLANILHA_ANALISE.getDescricao(), celulasPlanilhaAnalise, true, false, ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.LINHA_INICIAL_PLANILHA_ANALISE.getIndice(), null);
			    	
			       	arquivoExcel.gravarDadosEmCelula(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.NOME_PLANILHA_CIRURGIAS_REALIZADAS.getDescricao(), celulasPlanilhaCirurgiasRealizadas, true, false, ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.LINHA_INICIAL_PLANILHA_CIRURGIAS_REALIZADAS.getIndice(), null);
			    	
			       	arquivoExcel.gravarDadosEmCelula(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.NOME_PLANILHA_CIRURGIAS_NAO_REALIZADAS.getDescricao(), celulasPlanilhaCirurgiasNaoRealizadas, true, false, ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.LINHA_INICIAL_PLANILHA_CIRURGIAS_NAO_REALIZADAS.getIndice(), null);
			       	
			       	arquivoExcel.gravarDadosEmCelula(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.NOME_PLANILHA_COMPLEMENTOS.getDescricao(), celulasPlanilhaComplementos, true, false, ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.LINHA_INICIAL_PLANILHA_COMPLEMENTOS_TEMPO_DE_ESPERA.getIndice(), null);
			       	arquivoExcel.setAlturaDaLinha(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.NOME_PLANILHA_COMPLEMENTOS.getDescricao(), ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.LINHA_INICIAL_PLANILHA_COMPLEMENTOS_CIRURGIAS_REALIZADOS_COM_MAIOR_TEMPO_DE_ESPERA.getIndice(), 63 * 120);
				}
			}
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
	
	private ArrayList<CelulaExcel> criarLinhaFilaNominal(TempoDeEsperaPorProcedimentoGEFIC entradaNaFila, int linha)
	{
		ArrayList<CelulaExcel> celulas = new ArrayList<CelulaExcel>();
		
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.INDICE_COLUNA_ESTABELECIMENTO.getIndice(), entradaNaFila.getEstabelecimento(), ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.INDICE_COLUNA_ESTABELECIMENTO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.INDICE_COLUNA_ESPECIALIDADE.getIndice(), entradaNaFila.getEspecialidade(), ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.INDICE_COLUNA_ESPECIALIDADE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.INDICE_COLUNA_SUBESPECIALIDADE.getIndice(), entradaNaFila.getSubespecialidade(), ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.INDICE_COLUNA_SUBESPECIALIDADE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.INDICE_COLUNA_PROCEDIMENTO.getIndice(), entradaNaFila.getProcedimento(), ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.INDICE_COLUNA_PROCEDIMENTO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.INDICE_COLUNA_REALIZADOS.getIndice(), entradaNaFila.getProcedimentosRealizados(), ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.INDICE_COLUNA_REALIZADOS.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.INDICE_COLUNA_REALIZADOS_POR_TEMPO_DE_ESPERA.getIndice(), entradaNaFila.getRealizadosPorTempoDeEspera(), ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.INDICE_COLUNA_REALIZADOS_POR_TEMPO_DE_ESPERA.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.INDICE_COLUNA_PACIENTES_NA_FILA.getIndice(), entradaNaFila.getPacientesNaFila(), ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.INDICE_COLUNA_PACIENTES_NA_FILA.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.INDICE_COLUNA_TEMPO_MEDIO_DE_ESPERA.getIndice(), entradaNaFila.getTempoMedioDeEspera(), ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.INDICE_COLUNA_TEMPO_MEDIO_DE_ESPERA.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.INDICE_COLUNA_TEMPO_MAXIMO_DE_ESPERA.getIndice(), entradaNaFila.getTempoMaximoDeEspera(), ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.INDICE_COLUNA_TEMPO_MAXIMO_DE_ESPERA.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.INDICE_COLUNA_SITUACAO_TEMPO_MEDIO_DE_ESPERA.getIndice(), entradaNaFila.getSituacaoTempoMedioDeEspera(), ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.INDICE_COLUNA_SITUACAO_TEMPO_MEDIO_DE_ESPERA.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.INDICE_COLUNA_SITUACAO_TEMPO_MAXIMO_DE_ESPERA.getIndice(), entradaNaFila.getSituacaoTempoMaximoDeEspera(), ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.INDICE_COLUNA_SITUACAO_TEMPO_MAXIMO_DE_ESPERA.getTipo()));
		
		return celulas;
	}
	
	private ArrayList<CelulaExcel> criarLinhaCirurgiaRealizada(TempoDeEsperaPorProcedimentoGEFIC entradaNaFila, int linha, boolean ehOPM)
	{
		ArrayList<CelulaExcel> celulas = new ArrayList<CelulaExcel>();
		
		String textoDaLinha = ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.TEXTO_ITEM_CIRURGIAS_REALIZADAS.getDescricao();
		textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_DESCRICAO_PROCEDIMENTO.getDescricao(), entradaNaFila.getProcedimento());
		textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_QUANTIDADE_CIRURGIAS_REALIZADAS.getDescricao(), "" + entradaNaFila.getProcedimentosRealizados());
		
		if(entradaNaFila.getProcedimentosRealizados() == 1)
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_PLURAL_LETRA_S_CIRURGIA_REALIZADA_PROCEDIMENTO.getDescricao(), "");
		else
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_PLURAL_LETRA_S_CIRURGIA_REALIZADA_PROCEDIMENTO.getDescricao(), "s");
		
		if(ehOPM)
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_TIPO_FILA.getDescricao(), ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.TEXTO_ENTREGA.getDescricao());
		else
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_TIPO_FILA.getDescricao(), ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.TEXTO_CIRURGIA.getDescricao());
		
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.INDICE_COLUNA_DESCRITIVO_CIRURGIAS_REALIZADAS.getIndice(), textoDaLinha, "String"));
		
		return celulas;
	}
	
	private ArrayList<CelulaExcel> criarLinhaCirurgiaNaoRealizada(TempoDeEsperaPorProcedimentoGEFIC entradaNaFila, int linha, boolean ehOPM)
	{
		ArrayList<CelulaExcel> celulas = new ArrayList<CelulaExcel>();
		
		String textoDaLinha = ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.TEXTO_ITEM_CIRURGIAS_NAO_REALIZADAS.getDescricao();
		textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_DESCRICAO_PROCEDIMENTO.getDescricao(), entradaNaFila.getProcedimento());
		textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_PACIENTES_NA_FILA.getDescricao(), "" + entradaNaFila.getPacientesNaFila());
		
		if(entradaNaFila.getPacientesNaFila() == 1)
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_PLURAL_LETRA_S_PACIENTES.getDescricao(), "");
		else
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_PLURAL_LETRA_S_PACIENTES.getDescricao(), "s");
		
		textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_MEDIA_DIAS_DE_ESPERA.getDescricao(), "" + entradaNaFila.getTempoMedioDeEspera());
		
		if(entradaNaFila.getTempoMedioDeEspera() == 1)
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_PLURAL_LETRA_S_TEMPO_MEDIO.getDescricao(), "");
		else
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_PLURAL_LETRA_S_TEMPO_MEDIO.getDescricao(), "s");
		
		textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_MAXIMO_DIAS_DE_ESPERA.getDescricao(), "" + entradaNaFila.getTempoMaximoDeEspera());
		
		if(entradaNaFila.getTempoMaximoDeEspera() == 1)
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_PLURAL_LETRA_S_TEMPO_MAXIMO.getDescricao(), "");
		else
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_PLURAL_LETRA_S_TEMPO_MAXIMO.getDescricao(), "s");
		
		if(ehOPM)
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_TIPO_FILA.getDescricao(), ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.TEXTO_ENTREGA.getDescricao());
		else
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_TIPO_FILA.getDescricao(), ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.TEXTO_CIRURGIA.getDescricao());
		
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.INDICE_COLUNA_DESCRITIVO_CIRURGIAS_NAO_REALIZADAS.getIndice(), textoDaLinha, "String"));
		
		return celulas;
	}
	
	private ArrayList<CelulaExcel> criarCabecalhoCirurgiaNaoRealizada(int quantidadeFilas, int linha, boolean ehOPM)
	{
		ArrayList<CelulaExcel> celulas = new ArrayList<CelulaExcel>();
		
		String textoDaLinha = ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.TEXTO_RESUMO_CIRURGIAS_NAO_REALIZADAS.getDescricao();
		textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_QUANTIDADE_FILAS.getDescricao(), Utils.numeroPorExtenso(quantidadeFilas));
	
		if(quantidadeFilas == 1)
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_PLURAL_LETRA_S_PROCEDIMENTOS.getDescricao(), "");
		else
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_PLURAL_LETRA_S_PROCEDIMENTOS.getDescricao(), "s");
		
		if(ehOPM)
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_TIPO_FILA.getDescricao(), ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.TEXTO_ENTREGA.getDescricao());
		else
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_TIPO_FILA.getDescricao(), ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.TEXTO_CIRURGIA.getDescricao());
		
		textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_QUANTIDADE_ANALISADA.getDescricao(), Utils.numeroPorExtenso(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.QUANTIDADE_MAXIMA_ANALISE.getIndice()));
		
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.INDICE_COLUNA_DESCRITIVO_CIRURGIAS_NAO_REALIZADAS.getIndice(), textoDaLinha, "String"));
		
		return celulas;
	}
	
	private ArrayList<CelulaExcel> criarCabecalhoCirurgiaRealizada(int quantidadeRealizada, int quantidadeRealizadaNoTempoDeEspera, int linha, boolean ehOPM)
	{
		ArrayList<CelulaExcel> celulas = new ArrayList<CelulaExcel>();
		
		String textoDaLinha = ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.TEXTO_RESUMO_CIRURGIAS_REALIZADAS.getDescricao();
		
		if(quantidadeRealizada == 1)
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_PLURAL_LETRA_S_CIRURGIA_REALIZADA_TOTAL.getDescricao(), "");
		else
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_PLURAL_LETRA_S_CIRURGIA_REALIZADA_TOTAL.getDescricao(), "s");
		
		textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_TOTAL_REALIZADO.getDescricao(), "" + quantidadeRealizada);
		textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_QUANTIDADE_CIRURGIAS_REALIZADAS.getDescricao(), "" + quantidadeRealizadaNoTempoDeEspera);
		
		double porcentagem;
		if(quantidadeRealizada == 0)
			porcentagem = 0;
		else
			porcentagem = 1.0 * quantidadeRealizadaNoTempoDeEspera / quantidadeRealizada * 100;
		
		DecimalFormat df = new DecimalFormat("0.0");
		
		textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_PORCENTAGEM_REALIZADA.getDescricao(), "" + df.format(porcentagem));
		
		if(ehOPM)
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_TIPO_FILA.getDescricao(), ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.TEXTO_ENTREGA.getDescricao());
		else
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_TIPO_FILA.getDescricao(), ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.TEXTO_CIRURGIA.getDescricao());
		
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.INDICE_COLUNA_DESCRITIVO_CIRURGIAS_REALIZADAS.getIndice(), textoDaLinha, "String"));
		
		return celulas;
	}
	
	private ArrayList<CelulaExcel> criarLinhaTemposDeEspera(LocalDate dataAnalise, int qtdeAnalisada, int qtdeTempoMedioMenor, int qtdeTempoMaximoMenor)
	{
		ArrayList<CelulaExcel> celulas = new ArrayList<CelulaExcel>();
		
		String textoDaLinha = ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.TEXTO_TEMPO_ESPERA.getDescricao();
		textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_QUANTIDADE_ANALISADA.getDescricao(), "" + qtdeAnalisada);
		
		LocalDate competenciaAnterior = dataAnalise.minusMonths(1);
		textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_MES_ANO_ATUAL.getDescricao(), "" + meses.getMeses().get(dataAnalise.getMonthValue() - 1).getMesDescricao().toLowerCase() + " de " + dataAnalise.getYear());
		textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_MES_ANO_ANTERIOR.getDescricao(), "" + meses.getMeses().get(competenciaAnterior.getMonthValue() - 1).getMesDescricao().toLowerCase() + " de " + competenciaAnterior.getYear());
		
		if(qtdeTempoMedioMenor == 0)
		{
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_SITUACAO_TEMPO_MEDIO_DE_ESPERA.getDescricao(), ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.TEXTO_SEM_REDUCAO_TEMPO_MEDIO_DE_ESPERA.getDescricao());
		}
		else
		{
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_SITUACAO_TEMPO_MEDIO_DE_ESPERA.getDescricao(), ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.TEXTO_COM_REDUCAO_TEMPO_MEDIO_DE_ESPERA.getDescricao());
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_QUANTIDADE_PROCEDIMENTOS.getDescricao(), "" + qtdeTempoMedioMenor);
			if(qtdeTempoMedioMenor > 1)
				textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_PLURAL_LETRA_S_PROCEDIMENTOS.getDescricao(), "s");
			else
				textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_PLURAL_LETRA_S_PROCEDIMENTOS.getDescricao(), "");
		}
		
		if(qtdeTempoMaximoMenor == 0)
		{
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_SITUACAO_TEMPO_MAXIMO_DE_ESPERA.getDescricao(), ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.TEXTO_SEM_REDUCAO_TEMPO_MAXIMO_DE_ESPERA.getDescricao());
		}
		else
		{
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_SITUACAO_TEMPO_MAXIMO_DE_ESPERA.getDescricao(), ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.TEXTO_COM_REDUCAO_TEMPO_MAXIMO_DE_ESPERA.getDescricao());
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_QUANTIDADE_PROCEDIMENTOS.getDescricao(), "" + qtdeTempoMaximoMenor);
			if(qtdeTempoMaximoMenor > 1)
				textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_PLURAL_LETRA_S_PROCEDIMENTOS.getDescricao(), "s");
			else
				textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_PLURAL_LETRA_S_PROCEDIMENTOS.getDescricao(), "");
		}
				
		celulas.add(new CelulaExcel(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.LINHA_INICIAL_PLANILHA_COMPLEMENTOS_TEMPO_DE_ESPERA.getIndice(), ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.INDICE_COLUNA_DESCRITIVO_COMPLEMENTOS.getIndice(), textoDaLinha, "String"));
		
		return celulas;
	}
	
	private ArrayList<CelulaExcel> criarLinhaConclusao(int qtdeRealizada, int qtdeRealizadaNoTempo, boolean ehOPM, String estabelecimento)
	{
		ArrayList<CelulaExcel> celulas = new ArrayList<CelulaExcel>();
		
		String textoDaLinha = ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.TEXTO_CIRURGIAS_REALIZADAS_NO_TEMPO.getDescricao();
		textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_TOTAL_REALIZADO.getDescricao(), "" + qtdeRealizada);
		
		if(ehOPM)
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_TIPO_FILA.getDescricao(), ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.TEXTO_ENTREGA.getDescricao());
		else
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_TIPO_FILA.getDescricao(), ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.TEXTO_CIRURGIA.getDescricao());

		if(qtdeRealizada == 1)
		{
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_PLURAL_LETRA_S_CIRURGIA_REALIZADA_PROCEDIMENTO.getDescricao(), "");
		}
		else
		{
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_PLURAL_LETRA_S_CIRURGIA_REALIZADA_PROCEDIMENTO.getDescricao(), "s");
		}
		
		textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_TOTAL_REALIZADO_NO_TEMPO.getDescricao(), "" + qtdeRealizadaNoTempo);
		
		if(qtdeRealizadaNoTempo == 1)
		{
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_PLURAL_LETRA_S_PROCEDIMENTOS.getDescricao(), "");
		}
		else
		{
			textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_PLURAL_LETRA_S_PROCEDIMENTOS.getDescricao(), "s");
		}
		
		textoDaLinha = textoDaLinha.replaceAll(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.MASCARA_ESTABELECIMENTO.getDescricao(), estabelecimento);
				
		celulas.add(new CelulaExcel(ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.LINHA_INICIAL_PLANILHA_COMPLEMENTOS_CIRURGIAS_REALIZADOS_COM_MAIOR_TEMPO_DE_ESPERA.getIndice(), ParametrosArquivoGEFICAnaliseTempoDeEsperaPorProcedimento.INDICE_COLUNA_DESCRITIVO_COMPLEMENTOS.getIndice(), textoDaLinha, "String"));
		
		return celulas;
	}
	
}
