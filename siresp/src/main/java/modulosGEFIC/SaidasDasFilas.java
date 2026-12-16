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
import dadosGerais.ParametrosArquivoConsolidadoGEFIC;
import dadosGerais.ParametrosArquivoGEFICFilas;
import dadosGerais.ParametrosArquivoGEFICFilasRelatorio;
import dadosGerais.ParametrosArquivoGEFICSaidaPacientesAgrupado;
import dadosGerais.ParametrosArquivoUrgenciaPlanilhaFinalizadoAgrupado;
import interacao_externa.AcoesArquivoExcel;
import interacao_externa.ExcelBinder;
import modelosDados.CelulaExcel;
import modelosDados.DadoAnaliticoSaidaAgrupadoPacienteGEFIC;
import modelosDados.DadoAnaliticoSaidaPacienteGEFIC;
import modelosDados.Demanda;
import modelosDados.FilaGEFIC;
import modelosDados.StatusNormalizadosGEFIC;
import modelosDados.TempoDeEspera;
import modelosDados.UrgenciaFinalizadoAgrupado;
import tratamentoDeArquivos.Arquivo;
import tratamentoDeArquivos.Pasta;
import utils.Utils;

public class SaidasDasFilas 
{
	private String pastaBase;
	private String pastaBaseDadosGEFIC;
	private String ambiente;
	private MesesFormatados meses;
	private IdentificadoresPastasCompartilhadasCDIDRGEFIC diretoriosCDIDR;
	
	public SaidasDasFilas() 
	{
		meses = new MesesFormatados();
	}	
	
	public SaidasDasFilas(String pastaBase, String ambiente, boolean ehOPM)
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
	
	public String gerarRelacaoDeSaidas(String competencia, String dataArquivo, boolean ehOPM)
	{
		ArrayList<StatusNormalizadosGEFIC> listaStatus = new ArrayList<StatusNormalizadosGEFIC>();
    	
    	System.out.println(pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getArquivoStatusNormalizados());
    	
    	try (FileInputStream in = new FileInputStream(pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getArquivoStatusNormalizados())) {
    		listaStatus = ExcelBinder.readSheet(in, StatusNormalizadosGEFIC.class, 0, 0, true);
        }
		catch(Exception e)
		{
			e.printStackTrace();
			return null;
			
		}
    	
    	HashMap<String, String> classificacaoStatus = new HashMap<String, String>();
    	
    	for(StatusNormalizadosGEFIC status : listaStatus)
    	{
    		if((!ehOPM && status.getModulo().toUpperCase().equals(ParametrosArquivoConsolidadoGEFIC.TEXTO_CIRURGIA_ELETIVA.getDescricao())) ||
    		   (ehOPM && status.getModulo().toUpperCase().equals(ParametrosArquivoConsolidadoGEFIC.TEXTO_OPM.getDescricao())))
    		{
    			if(status.getRealizado().equals(ParametrosArquivoConsolidadoGEFIC.TEXTO_SIM.getDescricao()))
    			{
    				classificacaoStatus.put(status.getStatus(), IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_PROCEDIMENTO_REALIZADO.getTextoIdentificador());
    			}
    			else
    			{
    				classificacaoStatus.put(status.getStatus(), IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_REGISTRO_CANCELADO.getTextoIdentificador());
    			}
    		}    			
    	}
		
		String pastaTipoFila;
		
		if(ehOPM)
			pastaTipoFila = "OPM";
		else
			pastaTipoFila = "ELETIVAS";
		
		LocalDate inicioCompetencia = LocalDate.parse("01/" + competencia, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
		LocalDate finalCompetencia = inicioCompetencia.with(TemporalAdjusters.lastDayOfMonth());
		
		LocalDate dataDownload = LocalDate.parse(dataArquivo, DateTimeFormatter.ofPattern("dd/MM/yyyy"));
		
		HashMap<String, ArrayList<DadoAnaliticoSaidaAgrupadoPacienteGEFIC>> filaPorEstabelecimento = new HashMap<String, ArrayList<DadoAnaliticoSaidaAgrupadoPacienteGEFIC>>();
		
		//consolidados urgência
    	ArrayList<DadoAnaliticoSaidaAgrupadoPacienteGEFIC> filaGEFIC = new ArrayList<DadoAnaliticoSaidaAgrupadoPacienteGEFIC>();
    	
    	System.out.println(pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaArquivosBaixados());
    	
    	String caminhoArquivo = caminhoArquivoBaixado(LocalDate.parse(dataArquivo, DateTimeFormatter.ofPattern("dd/MM/yyyy")), ehOPM);
    	
    	AcoesArquivoExcel arquivoExcel = new AcoesArquivoExcel(caminhoArquivo, 0);
    	//arquivoExcel.tentarRecuperarArquivo();
//    	arquivoExcel.abrirPlanilha(0, 0);
//    	String nomePlanilha = arquivoExcel.getNomePlanilhaDaPosicao(0);
//    	arquivoExcel.gravarDadosEmCelula(nomePlanilha, new ArrayList<CelulaExcel>(), false, false, 0, null);
    	
    	try (FileInputStream in = new FileInputStream(caminhoArquivo)) {
    		filaGEFIC = ExcelBinder.readSheet(in, DadoAnaliticoSaidaAgrupadoPacienteGEFIC.class, 0, ParametrosArquivoGEFICSaidaPacientesAgrupado.LINHA_INICIAL_ARQUIVO.getIndice() - 1, true);
        }
		catch(Exception e)
		{
			e.printStackTrace();
			return null;
			
		}
    	
    	Iterator<DadoAnaliticoSaidaAgrupadoPacienteGEFIC> entradasNaFila = filaGEFIC.iterator();
    	while(entradasNaFila.hasNext())
    	{
    		DadoAnaliticoSaidaAgrupadoPacienteGEFIC entradaNaFila = entradasNaFila.next();
    		
    		LocalDate dataSaidaDaFila = LocalDate.parse(entradaNaFila.getDataSaida(), DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    		
    		if(dataSaidaDaFila.isBefore(inicioCompetencia) || dataSaidaDaFila.isAfter(finalCompetencia))
    			entradasNaFila.remove();
    		else
    		{
    			String classificacao = classificacaoStatus.get(entradaNaFila.getMotivoSaida());
    			
    			if(classificacao == null)
    				entradaNaFila.setSituacao("-");
    			else
    				entradaNaFila.setSituacao(classificacao);
    		}
    	}
    	
    	Collections.sort(filaGEFIC, Comparator
    		    .comparing(DadoAnaliticoSaidaAgrupadoPacienteGEFIC::getEspecialidade)
    		    .thenComparing(DadoAnaliticoSaidaAgrupadoPacienteGEFIC::getSubespecialidade)
    		    .thenComparing(DadoAnaliticoSaidaAgrupadoPacienteGEFIC::getProcedimento)
    		);	
    	
    	ArrayList<CelulaExcel> celulas = new ArrayList<CelulaExcel>();
    	int linhaArquivo = ParametrosArquivoGEFICSaidaPacientesAgrupado.LINHA_INICIAL_ARQUIVO.getIndice();
    	
    	for(DadoAnaliticoSaidaAgrupadoPacienteGEFIC entradaNaFila : filaGEFIC)
    	{
    		if(filaPorEstabelecimento.containsKey(entradaNaFila.getEstabelecimento()))
    		{
    			ArrayList<DadoAnaliticoSaidaAgrupadoPacienteGEFIC> filaDoEstabelecimento = filaPorEstabelecimento.get(entradaNaFila.getEstabelecimento());
    			filaDoEstabelecimento.add(entradaNaFila);
    		}
    		else
    		{
    			ArrayList<DadoAnaliticoSaidaAgrupadoPacienteGEFIC> filaDoEstabelecimento = new ArrayList<DadoAnaliticoSaidaAgrupadoPacienteGEFIC>();
    			filaDoEstabelecimento.add(entradaNaFila);
    			
    			filaPorEstabelecimento.put(entradaNaFila.getEstabelecimento(), filaDoEstabelecimento);
    		}
    		
    		celulas.addAll(criarLinhaSaida(entradaNaFila, linhaArquivo));
    		
    		linhaArquivo++;
    	}
    	
    	String pastaArquivoVazio = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaAutomatizacao();
    	Arquivo arquivo = new Arquivo(pastaArquivoVazio, diretoriosCDIDR.getArquivoSaidasVazio());
    	
    	String destinoArquivo = copiarArquivoVazioParaPastaFilas(arquivo, dataDownload, pastaTipoFila, null);
    	
    	arquivo = new Arquivo(destinoArquivo, diretoriosCDIDR.getArquivoSaidasVazio());
    	
    	String nome = diretoriosCDIDR.getArquivoSaidasVazio().replaceAll(" - VAZIO", "");
    	arquivo.renomear(nome);
    	
    	arquivoExcel = new AcoesArquivoExcel(arquivo.getCaminhoCompleto(), ParametrosArquivoGEFICFilasRelatorio.LINHA_INICIAL_ARQUIVO.getIndice());
    	arquivoExcel.gravarDadosEmCelula(ParametrosArquivoGEFICSaidaPacientesAgrupado.NOME_PLANILHA.getDescricao(), celulas, true, false, ParametrosArquivoGEFICSaidaPacientesAgrupado.LINHA_INICIAL_ARQUIVO.getIndice(), null);
    	
    	for(String estabelecimento : filaPorEstabelecimento.keySet())
    	{
    		celulas = new ArrayList<CelulaExcel>();
        	linhaArquivo = ParametrosArquivoGEFICSaidaPacientesAgrupado.LINHA_INICIAL_ARQUIVO.getIndice();
        	
    		ArrayList<DadoAnaliticoSaidaAgrupadoPacienteGEFIC> fila = filaPorEstabelecimento.get(estabelecimento);
    		
    		for(DadoAnaliticoSaidaAgrupadoPacienteGEFIC entradaNaFila : fila)
        	{
        		celulas.addAll(criarLinhaSaida(entradaNaFila, linhaArquivo));
        		
        		linhaArquivo++;
        	}
        	
        	pastaArquivoVazio = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaAutomatizacao();
        	arquivo = new Arquivo(pastaArquivoVazio, diretoriosCDIDR.getArquivoSaidasVazio());
        	
        	destinoArquivo = copiarArquivoVazioParaPastaFilas(arquivo, dataDownload, pastaTipoFila, estabelecimento);
        	
        	arquivo = new Arquivo(destinoArquivo, diretoriosCDIDR.getArquivoSaidasVazio());
        	
        	//nome = "Realizados - " + estabelecimento + ".xlsx";
        	nome = diretoriosCDIDR.getArquivoSaidasVazio().replaceAll(" - VAZIO", "");
        	arquivo.renomear(nome);
        	
        	arquivoExcel = new AcoesArquivoExcel(arquivo.getCaminhoCompleto(), ParametrosArquivoGEFICSaidaPacientesAgrupado.LINHA_INICIAL_ARQUIVO.getIndice());
        	arquivoExcel.gravarDadosEmCelula(ParametrosArquivoGEFICSaidaPacientesAgrupado.NOME_PLANILHA.getDescricao(), celulas, true, false, ParametrosArquivoGEFICSaidaPacientesAgrupado.LINHA_INICIAL_ARQUIVO.getIndice(), null);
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
	
	private ArrayList<CelulaExcel> criarLinhaSaida(DadoAnaliticoSaidaAgrupadoPacienteGEFIC entradaNaFila, int linha)
	{
		ArrayList<CelulaExcel> celulas = new ArrayList<CelulaExcel>();
		
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_ESTABELECIMENTO.getIndice(), entradaNaFila.getEstabelecimento(), ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_ESTABELECIMENTO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_COMPETENCIA.getIndice(), LocalDate.parse(entradaNaFila.getDataSaida(), DateTimeFormatter.ofPattern(ParametrosArquivoGEFICFilasRelatorio.INDICE_COLUNA_DATA_INDICACAO.getFormato())), ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_COMPETENCIA.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_PACIENTE.getIndice(), entradaNaFila.getPaciente(), ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_PACIENTE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_DATA_SAIDA.getIndice(), LocalDate.parse(entradaNaFila.getDataSaida(), DateTimeFormatter.ofPattern(ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_DATA_SAIDA.getFormato())), ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_DATA_SAIDA.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_MOTIVO_SAIDA.getIndice(), entradaNaFila.getMotivoSaida(), ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_MOTIVO_SAIDA.getTipo()));
		
		if(entradaNaFila.getDataNascimento().equals(""))
			celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_DATA_NASCIMENTO.getIndice(), "", "String"));
		else
			celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_DATA_NASCIMENTO.getIndice(), LocalDate.parse(entradaNaFila.getDataNascimento(), DateTimeFormatter.ofPattern(ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_DATA_NASCIMENTO.getFormato())), ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_DATA_NASCIMENTO.getTipo()));
		
		if(entradaNaFila.getIdade().equals(""))
			celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_IDADE.getIndice(), "", "String"));
		else
			celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_IDADE.getIndice(), Integer.parseInt(entradaNaFila.getIdade()), ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_IDADE.getTipo()));
		
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_ESPECIALIDADE.getIndice(), entradaNaFila.getEspecialidade(), ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_ESPECIALIDADE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_SUBESPECIALIDADE.getIndice(), entradaNaFila.getSubespecialidade(), ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_SUBESPECIALIDADE.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_PROCEDIMENTO.getIndice(),entradaNaFila.getProcedimento(), ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_PROCEDIMENTO.getTipo()));
		celulas.add(new CelulaExcel(linha, ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_SITUACAO.getIndice(), entradaNaFila.getSituacao(), ParametrosArquivoGEFICSaidaPacientesAgrupado.INDICE_COLUNA_SITUACAO.getTipo()));
		
		return celulas;
	}
	
	private String caminhoArquivoBaixado(LocalDate data, boolean ehOPM)
	{
		String nomeArquivo;
		
		nomeArquivo = data.getYear() + "\\" + meses.getMeses().get(data.getMonthValue() - 1).getMesNumero() + " - " + Utils.primeiraMaiuscula(meses.getMeses().get(data.getMonthValue() - 1).getMesDescricao()) + " de " + data.getYear() + "\\" + data.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"));
		
		if(ehOPM)
			nomeArquivo += "\\" + ParametrosArquivoGEFICFilas.NOME_ARQUIVO_SAIDAS_OPM.getDescricao().replace(ParametrosArquivoGEFICFilas.MASCARA_DATA_DOWNLOAD.getDescricao(), data.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))).replace(ParametrosArquivoGEFICFilas.MASCARA_STATUS.getDescricao(), IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_ENTREGA_REALIZADA.getTextoIdentificador());
		else
			nomeArquivo += "\\" + ParametrosArquivoGEFICFilas.NOME_ARQUIVO_SAIDAS.getDescricao().replace(ParametrosArquivoGEFICFilas.MASCARA_DATA_DOWNLOAD.getDescricao(), data.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))).replace(ParametrosArquivoGEFICFilas.MASCARA_STATUS.getDescricao(), IdentificadoresPaginaWebGEFIC.TEXTO_STATUS_PROCEDIMENTO_REALIZADO.getTextoIdentificador());
		
		String caminhoArquivo = pastaBaseDadosGEFIC + "\\" + diretoriosCDIDR.getPastaArquivosBaixados() + "\\" + nomeArquivo;
		
		return caminhoArquivo;
	}
	
}
