package modelosDados;

import java.util.ArrayList;

public class TempoDeEspera 
{
	public TempoDeEspera()
	{
		setTempos(new ArrayList<Integer>());
		setSomaTempos(0);
		setMaximoTempo(0);
	}
	
	private ArrayList<Integer> tempos;
	private int somaTempos;
	private int maximoTempo;
	
	public ArrayList<Integer> getTempos() {
		return tempos;
	}
	

	public void setTempos(ArrayList<Integer> tempos) {
		this.tempos = tempos;
	}


	public int getSomaTempos() {
		return somaTempos;
	}


	public void setSomaTempos(int somaTempos) {
		this.somaTempos = somaTempos;
	}


	public int getMaximoTempo() {
		return maximoTempo;
	}


	public void setMaximoTempo(int maximoTempo) {
		this.maximoTempo = maximoTempo;
	}
	
	public void somarTempo(int tempo)
	{
		somaTempos += tempo;
	}
	
	public void atualizarTempoMaximo(int tempo)
	{
		if(tempo > maximoTempo)
			maximoTempo = tempo;
	}
	
	public void incluirTempoDeEspera(int tempo)
	{
		tempos.add(tempo);
		somarTempo(tempo);
		atualizarTempoMaximo(tempo);
	}
	
	public int getTempoMedio()
	{
		//System.out.println(somaTempos + " " + tempos.size());
		return (int)Math.round(1.0 * somaTempos / tempos.size());
	}

}
