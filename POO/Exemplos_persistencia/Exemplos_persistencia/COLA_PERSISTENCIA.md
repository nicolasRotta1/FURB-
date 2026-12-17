# Cola de prova — Persistência e I/O em Java

## Qual classe usar?

| Operação | Arquivo texto | Arquivo binário |
|---|---|---|
| Criar (recria) | `PrintWriter(File)` (ou com charset) | `FileOutputStream → BufferedOutputStream → DataOutputStream` |
| Acrescentar no final | `PrintWriter(new FileOutputStream(file, true))` | `FileOutputStream(file, true) → BufferedOutputStream → DataOutputStream` |
| Ler | `Scanner(File, "UTF-8")` | `FileInputStream → BufferedInputStream → DataInputStream` |
| Alterar no meio do arquivo | Ler todas as linhas, alterar e recriar | `RandomAccessFile("rw")` + `seek()`; registros precisam ter tamanho fixo |
| Gravar/ler objetos | `FileOutputStream → BufferedOutputStream → XMLEncoder` / `FileInputStream → BufferedInputStream → XMLDecoder` | `FileOutputStream → BufferedOutputStream → ObjectOutputStream` / `FileInputStream → BufferedInputStream → ObjectInputStream` |
| Fechar | `try (PrintWriter/Scanner ...)` | `try (stream externo ...)`; fechar o mais externo fecha os internos |

`PrintWriter(File)` recria o arquivo. Serialização de objetos não tem append simples: leia a lista, altere em memória e regrave.

Para fontes salvas em UTF-8, compile com `javac -encoding UTF-8` (importante em JDK 17, cujo charset padrão depende do sistema).

## Hierarquia de streams

```text
OutputStream
├── FileOutputStream
├── ByteArrayOutputStream
├── ObjectOutputStream
└── FilterOutputStream
    ├── BufferedOutputStream
    ├── DataOutputStream
    └── PrintStream

InputStream
├── FileInputStream
├── ByteArrayInputStream
├── ObjectInputStream
└── FilterInputStream
    ├── BufferedInputStream
    └── DataInputStream

Writer
└── PrintWriter
```

## Armadilhas clássicas

- [ ] A **ordem de leitura = ordem de gravação**; o arquivo binário guarda bytes, não seus tipos.
- [ ] `new FileOutputStream(file)` apaga o conteúdo; `new FileOutputStream(file, true)` acrescenta.
- [ ] `PrintWriter(File)` recria o arquivo; para acrescentar, encadeie com `FileOutputStream(..., true)`.
- [ ] `read()` retorna `int`; `-1` indica fim do arquivo e não se confunde com o byte `255`.
- [ ] `DataInputStream` não tem `hasNext()`; leia registros em loop e encerre com `EOFException`.
- [ ] Feche o objeto mais externo do encadeamento; use try-with-resources.
- [ ] `flush()` envia os bytes do buffer; `close()` também faz flush.
- [ ] `seek(posicao)` é absoluto; `skipBytes(n)` avança relativamente.
- [ ] `writeUTF()` tem tamanho variável: 2 bytes de comprimento + bytes do texto.
- [ ] Campos `static` e `transient` não são serializados por `ObjectOutputStream`.
- [ ] Declare `serialVersionUID`; mudança incompatível pode gerar `InvalidClassException`.
- [ ] Não crie outro `ObjectOutputStream` para append: o novo cabeçalho pode causar `StreamCorruptedException`.
- [ ] `Scanner` e `printf` dependem de `Locale`; use `Locale.US` para decimal com ponto.
- [ ] Use o mesmo charset ao gravar e ler; prefira informar UTF-8 explicitamente.
- [ ] Checked exigem `try/catch` ou `throws`; unchecked herdam de `RuntimeException`.

## Exceções vistas

| Classe | Pai (cadeia relevante) | Tipo | Quando ocorre |
|---|---|---|---|
| `Exception` | `Throwable` | Checked (exceto subclasses `RuntimeException`) | Superclasse das exceções verificadas |
| `IOException` | `Exception` | Checked | Falha geral de I/O, stream fechado, leitura/gravação |
| `FileNotFoundException` | `IOException` | Checked | Arquivo inexistente ou caminho sem acesso ao abrir |
| `EOFException` | `IOException` | Checked | Leitura além do fim de um arquivo de dados |
| `NotSerializableException` | `ObjectStreamException` → `IOException` | Checked | Objeto/atributo não implementa `Serializable` |
| `InvalidClassException` | `ObjectStreamException` → `IOException` | Checked | Classe serializada incompatível, por exemplo UID divergente |
| `StreamCorruptedException` | `ObjectStreamException` → `IOException` | Checked | Cabeçalho/estrutura de stream de objetos inválida |
| `ClassNotFoundException` | `ReflectiveOperationException` → `Exception` | Checked | Classe gravada não está disponível na leitura |
| `InstantiationException` | `ReflectiveOperationException` → `Exception` | Checked | Bean não pode ser instanciado pelo `XMLEncoder` |
| `RuntimeException` | `Exception` | Unchecked | Base das exceções não verificadas |
| `NumberFormatException` | `IllegalArgumentException` → `RuntimeException` | Unchecked | Texto não pode ser convertido em número, como `"89,90"` |
| `SecurityException` | `RuntimeException` | Unchecked | Acesso negado por política/permissão |

## Tamanhos em `DataOutputStream`

| Método | Tamanho |
|---|---:|
| `writeByte` | 1 byte |
| `writeShort` | 2 bytes |
| `writeChar` | 2 bytes |
| `writeInt` | 4 bytes |
| `writeLong` | 8 bytes |
| `writeFloat` | 4 bytes |
| `writeDouble` | 8 bytes |
| `writeBoolean` | 1 byte |
| `writeUTF` | 2 bytes de comprimento + `n` bytes do texto |
