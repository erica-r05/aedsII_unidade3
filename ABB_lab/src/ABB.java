import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.function.Function;

public class ABB<K, V> implements IMapeamento<K, V>{

	// atributos
	private long comparacoes;
	private long inicio;
	private long termino;
	
	/**
	 * Construtor da classe.
	 * @param comparador o comparador a ser utilizado para organizar os elementos da árvore.  
	 */
	public ABB(Comparator<K> comparador) {

	}

	public Lista<V> recortar(K chaveInicio, K chaveFinal){
		Lista<V> resultado = new Lista<>();
		recortar(raiz, chaveInicio, chaveFinal, resultado);
		return resultado;
	}

	private void resultado(No<K, V> raiz, K chaveInicio, K chaveFinal, Lista<V> resultado ){
		if(raiz != null){
			int compararInicio = comparar(chaveInicio, raiz.getChave());
			int compararFinal = comparar(chaveFinal, raiz.getChave());
			if (comparaInicio < 0) {                          // A
				recortar(atual.getEsquerda(), inicio, fim, resultado);
			}
			if (comparaInicio <= 0 && comparaFim >= 0) {      // B
				resultado.inserir(atual.getItem());
			}
			if (comparaFim > 0) {                             // C
				recortar(atual.getDireita(), inicio, fim, resultado);
			}
		}
	}
	
	@Override
	public long getComparacoes() {
		return comparacoes;
	}

	@Override
	public double getTempo() {
		return (termino - inicio) / 1_000_000;
	}
}
