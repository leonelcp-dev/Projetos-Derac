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
import org.apache.poi.ss.formula.functions.Replace;

import com.sun.jna.platform.win32.Shell32Util;
import com.sun.jna.platform.win32.ShlObj;

import dadosGerais.IdentificadoresPaginaWebGEFIC;
import dadosGerais.IdentificadoresPastasCompartilhadasCDIDRGEFIC;
import dadosGerais.MesesFormatados;
import dadosGerais.ParametrosArquivoGEFICFilas;
import dadosGerais.ParametrosArquivoGEFICFilasRelatorio;
import dadosGerais.ParametrosArquivoGEFICTransferenciaPacientes;
import dadosGerais.ParametrosArquivoUrgenciaPlanilhaFinalizadoAgrupado;
import interacao_externa.AcoesArquivoExcel;
import interacao_externa.ExcelBinder;
import modelosDados.CelulaExcel;
import modelosDados.Demanda;
import modelosDados.FilaGEFIC;
import modelosDados.TempoDeEspera;
import modelosDados.TransferenciasGEFIC;
import modelosDados.UrgenciaFinalizadoAgrupado;
import tratamentoDeArquivos.Arquivo;
import tratamentoDeArquivos.Pasta;
import utils.Utils;

public class TransferenciasDeFilas 
{
	private String pastaBase;
	private String pastaBaseDadosGEFIC;
	private String ambiente;
	private MesesFormatados meses;
	private IdentificadoresPastasCompartilhadasCDIDRGEFIC diretoriosCDIDR;
	
	public TransferenciasDeFilas() 
	{
		meses = new MesesFormatados();
	}	
	
	public TransferenciasDeFilas(String pastaBase, String ambiente, boolean ehOPM)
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
	
	public String gerarArquivosTransferencia(String competencia, String dataArquivo)
	{
		String pastaTipoFila;
		
		LocalDate inicioCompetencia = LocalDate.parse("01/" + competencia, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
		LocalDate finalCompetencia = inicioCompetencia.with(TemporalAdjusters.lastDayOfMonth());
		
		LocalDate dataDownload = LocalDate.parse(dataArquivo, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
		
		HashMap<String, HashMap<String, ArrayList<TransferenciasGEFIC>>> transferenciasPorTipoFila = new HashMap<String, HashMap<String,ArrayList<TransferenciasGEFIC>>>();
		HashMap<String, ArrayList<CelulaExcel>> celulasPorTipoFila = new HashMap<String,ArrayList<CelulaExcel>>();
		
		//consolidados urgência
    	ArrayList<TransferenciasGEFIC> transferenciasGEFIC = new ArrayList<TransferenciasGEFIC>();
    	
    	System.out.println(pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaArquivosBaixados());
    	
    	String caminhoArquivo = caminhoArquivoBaixado(LocalDate.parse(dataArquivo, DateTimeFormatter.ofPattern("dd/MM/yyyy")));
    	
    	AcoesArquivoExcel arquivoExcel = new AcoesArquivoExcel(caminhoArquivo, 0);
    	//arquivoExcel.tentarRecuperarArquivo();
//    	arquivoExcel.abrirPlanilha(0, 0);
//    	String nomePlanilha = arquivoExcel.getNomePlanilhaDaPosicao(0);
//    	arquivoExcel.gravarDadosEmCelula(nomePlanilha, new ArrayList<CelulaExcel>(), false, false, 0, null);
    	
    	try (FileInputStream in = new FileInputStream(caminhoArquivo)) {
    		transferenciasGEFIC = ExcelBinder.readSheet(in, TransferenciasGEFIC.class, 0, ParametrosArquivoGEFICTransferenciaPacientes.LINHA_INICIAL_ARQUIVO.getIndice() - 1, true);
        }
		catch(Exception e)
		{
			e.printStackTrace();
			return null;
			
		}
    	
    	Iterator<TransferenciasGEFIC> entradasNaFila = transferenciasGEFIC.iterator();
    	while(entradasNaFila.hasNext())
    	{
    		TransferenciasGEFIC entradaNaFila = entradasNaFila.next();
    		
    		LocalDate dataTransferencia = LocalDate.parse(entradaNaFila.getDataTransferencia(), DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    		
    		if(dataTransferencia.isBefore(inicioCompetencia) || dataTransferencia.isAfter(finalCompetencia))
    			entradasNaFila.remove();
    	}
    	
//    	Collections.sort(transferenciasGEFIC, Comparator
//    		    .comparing(TransferenciasGEFIC::getEspecialidade)
//    		    .thenComparing(TransferenciasGEFIC::getSubespecialidade)
//    		    .thenComparing(TransferenciasGEFIC::getProcedimento)
//    		    .thenComparing(FilaGEFIC::getTempoEsperaNumerico).reversed()
//    		);	
    	
    	ArrayList<CelulaExcel> celulas = new ArrayList<CelulaExcel>();
    	int linhaArquivoEletiva = ParametrosArquivoGEFICTransferenciaPacientes.LINHA_INICIAL_ARQUIVO.getIndice();
    	int linhaArquivoOPM = ParametrosArquivoGEFICTransferenciaPacientes.LINHA_INICIAL_ARQUIVO.getIndice();
    	
		int linhaArquivo;
    	
    	for(TransferenciasGEFIC entradaNaFila : transferenciasGEFIC)
    	{
    		String tipoFila;
    		
    		if(entradaNaFila.getProcedimento().startsWith(ParametrosArquivoGEFICFilas.TEXTO_PREFIXO_PROCEDIMENTO_OPM.getDescricao()))
    		{
    			tipoFila = ParametrosArquivoGEFICFilas.TEXTO_OPM.getDescricao();
    			linhaArquivo = linhaArquivoOPM;
				linhaArquivoOPM++;
    		}
    		else
    		{
    			tipoFila = ParametrosArquivoGEFICFilas.TEXTO_ELETIVA.getDescricao();
				linhaArquivo = linhaArquivoEletiva;
				linhaArquivoEletiva++;
    		}
    		
    		if(transferenciasPorTipoFila.containsKey(tipoFila)) 
    		{
    			HashMap<String, ArrayList<TransferenciasGEFIC>> transferencias = transferenciasPorTipoFila.get(tipoFila);
    			
    			if(transferencias.containsKey(entradaNaFila.getEstabelecimentoOrigem()))
    			{
    				ArrayList<TransferenciasGEFIC> transferenciasDoEstabelecimento = transferencias.get(entradaNaFila.getEstabelecimentoOrigem());
    				transferenciasDoEstabelecimento.add(entradaNaFila);
    			}
    			else
    			{
    				ArrayList<TransferenciasGEFIC> transferenciasDoEstabelecimento = new ArrayList<TransferenciasGEFIC>();
    				transferenciasDoEstabelecimento.add(entradaNaFila);
    				transferencias.put(entradaNaFila.getEstabelecimentoOrigem(), transferenciasDoEstabelecimento);
    			}
    			
    			if(transferencias.containsKey(entradaNaFila.getEstabelecimentoDestino()))
    			{
    				ArrayList<TransferenciasGEFIC> transferenciasDoEstabelecimento = transferencias.get(entradaNaFila.getEstabelecimentoDestino());
    				transferenciasDoEstabelecimento.add(entradaNaFila);
    			}
    			else
    			{
    				ArrayList<TransferenciasGEFIC> transferenciasDoEstabelecimento = new ArrayList<TransferenciasGEFIC>();
    				transferenciasDoEstabelecimento.add(entradaNaFila);
    				transferencias.put(entradaNaFila.getEstabelecimentoDestino(), transferenciasDoEstabelecimento);
    			}
    		}
    		else
    		{
    			HashMap<String, ArrayList<TransferenciasGEFIC>> transferencias = new HashMap<String, ArrayList<TransferenciasGEFIC>>();
    			
    			ArrayList<TransferenciasGEFIC> transferenciasDoEstabelecimento = new ArrayList<TransferenciasGEFIC>();
    			transferenciasDoEstabelecimento.add(entradaNaFila);
    			transferencias.put(entradaNaFila.getEstabelecimentoOrigem(), transferenciasDoEstabelecimento);
    			
   				transferenciasDoEstabelecimento = new ArrayList<TransferenciasGEFIC>();
   				transferenciasDoEstabelecimento.add(entradaNaFila);
   				transferencias.put(entradaNaFila.getEstabelecimentoDestino(), transferenciasDoEstabelecimento);
   				
   				transferenciasPorTipoFila.put(tipoFila, transferencias);
    		}

    		if(celulasPorTipoFila.containsKey(tipoFila))
			{
				ArrayList<CelulaExcel> celulasDoTipoDaFila = celulasPorTipoFila.get(tipoFila);
				celulasDoTipoDaFila.addAll(criarLinhaTransferencia(entradaNaFila, linhaArquivo, null));
			}
			else
			{
				ArrayList<CelulaExcel> celulasDoTipoDaFila = new ArrayList<CelulaExcel>();
				celulasDoTipoDaFila.addAll(criarLinhaTransferencia(entradaNaFila, linhaArquivo, null));
				celulasPorTipoFila.put(tipoFila, celulasDoTipoDaFila);
			}
    	}
    	
    	for(String tipoFila : transferenciasPorTipoFila.keySet())
    	{
    		if(tipoFila.equals(ParametrosArquivoGEFICFilas.TEXTO_OPM.getDescricao()))
    			pastaTipoFila = "OPM";
    		else
    			pastaTipoFila = "ELETIVAS";
    		
    		if(celulasPorTipoFila.containsKey(tipoFila))
    		{
    			celulas = celulasPorTipoFila.get(tipoFila);
    			
		    	String pastaArquivoVazio = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaAutomatizacao();
		    	Arquivo arquivo = new Arquivo(pastaArquivoVazio, diretoriosCDIDR.getArquivoTransferenciasVazio());
		    			    	
		    	String destinoArquivo = copiarArquivoVazioParaPastaFilas(arquivo, dataDownload, pastaTipoFila, null);
		    	
		    	arquivo = new Arquivo(destinoArquivo, diretoriosCDIDR.getArquivoTransferenciasVazio());
		    	
		    	String nome = diretoriosCDIDR.getArquivoTransferenciasVazio().replace(" - VAZIO", "");
		    	arquivo.renomear(nome);
		    	
		    	arquivoExcel = new AcoesArquivoExcel(arquivo.getCaminhoCompleto(), ParametrosArquivoGEFICTransferenciaPacientes.LINHA_INICIAL_ARQUIVO.getIndice());
		    	arquivoExcel.gravarDadosEmCelula(ParametrosArquivoGEFICTransferenciaPacientes.NOME_PLANILHA.getDescricao(), celulas, true, false, ParametrosArquivoGEFICTransferenciaPacientes.LINHA_INICIAL_ARQUIVO.getIndice(), null);
		    	
		    	HashMap<String, ArrayList<TransferenciasGEFIC>> transferenciasDoEstabelecimento = transferenciasPorTipoFila.get(tipoFila);
		    	
		    	for(String estabelecimento : transferenciasDoEstabelecimento.keySet())
		    	{
		    		celulas = new ArrayList<CelulaExcel>();
		        	linhaArquivo = ParametrosArquivoGEFICTransferenciaPacientes.LINHA_INICIAL_ARQUIVO.getIndice();
		        	
		    		ArrayList<TransferenciasGEFIC> fila = transferenciasDoEstabelecimento.get(estabelecimento);
		    		
		    		for(TransferenciasGEFIC entradaNaFila : fila)
		        	{
		        		celulas.addAll(criarLinhaTransferencia(entradaNaFila, linhaArquivo, estabelecimento));
		        		
		        		linhaArquivo++;
		        	}
		        	
		        	pastaArquivoVazio = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaAutomatizacao();
		        	arquivo = new Arquivo(pastaArquivoVazio, diretoriosCDIDR.getArquivoTransferenciasVazio());
		        	
		        	destinoArquivo = copiarArquivoVazioParaPastaFilas(arquivo, dataDownload, pastaTipoFila, estabelecimento);
		        	
		        	arquivo = new Arquivo(destinoArquivo, diretoriosCDIDR.getArquivoTransferenciasVazio());
		        	
		        	//nome = "Realizados - " + estabelecimento + ".xlsx";
		        	nome = diretoriosCDIDR.getArquivoTransferenciasVazio().replace(" - VAZIO", "");
		        	arquivo.renomear(nome);
		        	
		        	arquivoExcel = new AcoesArquivoExcel(arquivo.getCaminhoCompleto(), ParametrosArquivoGEFICTransferenciaPacientes.LINHA_INICIAL_ARQUIVO.getIndice());
		        	arquivoExcel.gravarDadosEmCelula(ParametrosArquivoGEFICTransferenciaPacientes.NOME_PLANILHA.getDescricao(), celulas, true, false, ParametrosArquivoGEFICFilasRelatorio.LINHA_INICIAL_ARQUIVO.getIndice(), null);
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
	
	private ArrayList<CelulaExcel> criarLinhaTransferencia(TransferenciasGEFIC entradaNaFila, int linha, String estabelecimento)
	{
		ArrayList<CelulaExcel> celulas = new ArrayList<CelulaExcel>();
		
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICTransferenciaPacientes.INDICE_COLUNA_PACIENTE.getIndice(), entradaNaFila.getPaciente(), ParametrosArquivoGEFICTransferenciaPacientes.INDICE_COLUNA_PACIENTE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICTransferenciaPacientes.INDICE_COLUNA_CPF.getIndice(), entradaNaFila.getCPF(), ParametrosArquivoGEFICTransferenciaPacientes.INDICE_COLUNA_CPF.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICTransferenciaPacientes.INDICE_COLUNA_DATA_TRANSFERENCIA.getIndice(), LocalDate.parse(entradaNaFila.getDataTransferencia(), DateTimeFormatter.ofPattern(ParametrosArquivoGEFICTransferenciaPacientes.INDICE_COLUNA_DATA_TRANSFERENCIA.getFormato())), ParametrosArquivoGEFICTransferenciaPacientes.INDICE_COLUNA_DATA_TRANSFERENCIA.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICTransferenciaPacientes.INDICE_COLUNA_ESPECIALIDADE.getIndice(), entradaNaFila.getEspecialidade(), ParametrosArquivoGEFICTransferenciaPacientes.INDICE_COLUNA_ESPECIALIDADE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICTransferenciaPacientes.INDICE_COLUNA_SUBESPECIALIDADE.getIndice(), entradaNaFila.getSubespecialidade(), ParametrosArquivoGEFICTransferenciaPacientes.INDICE_COLUNA_SUBESPECIALIDADE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICTransferenciaPacientes.INDICE_COLUNA_PROCEDIMENTO.getIndice(), entradaNaFila.getProcedimento(), ParametrosArquivoGEFICTransferenciaPacientes.INDICE_COLUNA_PROCEDIMENTO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICTransferenciaPacientes.INDICE_COLUNA_ESTABELECIMENTO_ORIGEM.getIndice(), entradaNaFila.getEstabelecimentoOrigem(), ParametrosArquivoGEFICTransferenciaPacientes.INDICE_COLUNA_ESTABELECIMENTO_ORIGEM.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICTransferenciaPacientes.INDICE_COLUNA_ESTABELECIMENTO_DESTINO.getIndice(), entradaNaFila.getEstabelecimentoDestino(), ParametrosArquivoGEFICTransferenciaPacientes.INDICE_COLUNA_ESTABELECIMENTO_DESTINO.getTipo()));

		if(estabelecimento != null)
		{
			if(estabelecimento.equals(entradaNaFila.getEstabelecimentoOrigem()))
				celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICTransferenciaPacientes.INDICE_COLUNA_ORDEM_DA_TRANSFERENCIA.getIndice(), ParametrosArquivoGEFICTransferenciaPacientes.TEXTO_ORIGEM.getDescricao(), ParametrosArquivoGEFICTransferenciaPacientes.INDICE_COLUNA_ORDEM_DA_TRANSFERENCIA.getTipo()));
			else
				celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICTransferenciaPacientes.INDICE_COLUNA_ORDEM_DA_TRANSFERENCIA.getIndice(), ParametrosArquivoGEFICTransferenciaPacientes.TEXTO_DESTINO.getDescricao(), ParametrosArquivoGEFICTransferenciaPacientes.INDICE_COLUNA_ORDEM_DA_TRANSFERENCIA.getTipo()));
		}
		
		return celulas;
	}
	
	private String caminhoArquivoBaixado(LocalDate data)
	{
		String nomeArquivo;
		
		nomeArquivo = data.getYear() + "\\" + meses.getMeses().get(data.getMonthValue() - 1).getMesNumero() + " - " + Utils.primeiraMaiuscula(meses.getMeses().get(data.getMonthValue() - 1).getMesDescricao()) + " de " + data.getYear() + "\\" + data.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
		
			nomeArquivo += "\\" + ParametrosArquivoGEFICFilas.NOME_ARQUIVO_TRANSFERENCIAS.getDescricao().replace(ParametrosArquivoGEFICFilas.MASCARA_DATA_DOWNLOAD.getDescricao(), data.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))).replace(ParametrosArquivoGEFICFilas.MASCARA_STATUS.getDescricao(), IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_ENTREGA_REALIZADA.getTextoIdentificador());
		
		String caminhoArquivo = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaArquivosBaixados() + "\\" + nomeArquivo;
		
		return caminhoArquivo;
	}
	
}
