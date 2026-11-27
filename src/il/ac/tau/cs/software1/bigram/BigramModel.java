package il.ac.tau.cs.software1.bigram;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Locale;

//libraries added
import java.io.BufferedWriter;
import java.io.FileWriter;

public class BigramModel {
    public static final int MAX_VOCABULARY_SIZE = 14500;
    public static final String VOC_FILE_SUFFIX = ".voc";
    public static final String COUNTS_FILE_SUFFIX = ".counts";
    public static final String SOME_NUM = "some_num";
    public static final int ELEMENT_NOT_FOUND = -1;

    String[] mVocabulary;
    int[][] mBigramCounts;

    // DO NOT CHANGE THIS !!!
    public void initModel(String fileName) throws IOException {
        mVocabulary = buildVocabularyIndex(fileName);
        mBigramCounts = buildCountsArray(fileName, mVocabulary);
    }

    ///////////////////////////////////////////////////////////////////////////
    // Helper methods - already implemented for you. Use them!
    ///////////////////////////////////////////////////////////////////////////

    /*
     * Converts a single token (a whitespace-free piece of text from the file)
     * into the form in which it is stored in the vocabulary:
     *   - a token with at least one English letter  -> the token in lowercase
     *   - a token made only of digits (an integer)  -> SOME_NUM
     *   - anything else is not a legal word         -> null
     *
     * @pre: token != null
     */
    public static String normalizeWord(String token) {
        boolean hasLetter = false;
        boolean allDigits = !token.isEmpty();
        for (int i = 0; i < token.length(); i++) {
            char c = token.charAt(i);
            if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
                hasLetter = true;
            }
            if (c < '0' || c > '9') {
                allDigits = false;
            }
        }
        if (hasLetter) {
            return token.toLowerCase(Locale.ROOT);
        }
        if (allDigits) {
            return SOME_NUM;
        }
        return null;
    }

    /*
     * @pre: vocabulary != null
     * @post: $ret = the index of word in vocabulary, or ELEMENT_NOT_FOUND if
     * word is null or does not appear in it
     */
    public static int findIndex(String[] vocabulary, String word) {
        if (word == null) {
            return ELEMENT_NOT_FOUND;
        }
        for (int i = 0; i < vocabulary.length; i++) {
            if (word.equals(vocabulary[i])) {
                return i;
            }
        }
        return ELEMENT_NOT_FOUND;
    }

    ///////////////////////////////////////////////////////////////////////////
    // Questions 1 - 5: implement these
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public String[] buildVocabularyIndex(String fileName) throws IOException { // Question 1
        //set the initial var
        String[] vocabulary = new String[MAX_VOCABULARY_SIZE];// the list of the different words
        int voc_count = 0; //count the current size of different words
        //open the reading stream with buffle reader
        BufferedReader reader = new BufferedReader(new FileReader(new File(fileName)));
        String line;// the reader will read line after line
        
        //search for different words until read all the file or fill the array
        while ((voc_count < MAX_VOCABULARY_SIZE) && ((line = reader.readLine()) != null)) {
            String[] line_tokens = line.trim().split("\\s+"); //split the tokens in the line into an array
            for (String token : line_tokens) {
                if (voc_count < MAX_VOCABULARY_SIZE) {
                    String word = normalizeWord(token); //find the form for the current word
                    boolean is_word_legal = word != null; //token is illigal word => normalizeWord(token) = none
                    if (is_word_legal) { 
                        /* if the word is not in vocabulary (findIndex returns ELEMENT_NOT_FOUND),
                        so add the word to the vocabulary array */
                        if (findIndex(vocabulary, word) == ELEMENT_NOT_FOUND) {
                            vocabulary[voc_count] = word; //add the word
                            voc_count += 1; // increase the cocabulary counter by 1
                        }
                    }
                }
            }
        }
        // close the reading stream
        reader.close();

        /*If the file has fewer different words, the length of the returned array is
        exactly the number of different words (no empty cells at the end). */
        if (voc_count < MAX_VOCABULARY_SIZE) {
            String[] temp_vocabulary = new String[voc_count];
            for (int i = 0; i < voc_count; i++ ) {
                temp_vocabulary[i] = vocabulary[i];
            }
            vocabulary = temp_vocabulary;
        }
        return vocabulary; //return the array
    }

    /*
     * @post: mVocabulary = prev(mVocabulary)
     * @post: mBigramCounts = prev(mBigramCounts)
     */
    public int[][] buildCountsArray(String fileName, String[] vocabulary) throws IOException { // Question 2
        //set the initial var
        int voc_len = vocabulary.length; // the length of the vocabulary array
        int[][] counts = new int[voc_len][voc_len];// the 2-dim of the words_pairs count (initial val is 0)
        //open the reading stream with buffle reader
        BufferedReader reader = new BufferedReader(new FileReader(new File(fileName)));
        String line;// the reader will read line after line
        
        //read the file line after line, and look for pairs
        while ((line = reader.readLine()) != null) {
            //sets the initial var for the curr line
            String[] line_tokens = line.trim().split("\\s+"); //split the tokens in the line into an array
            String curr_word; //represent the current word in order
            String prev_word; //represent the word before the current word
            int curr_index; //represent the index of the current word in vocabulary array
            int prev_index; //represent the index of the prev word in vocabulary array
            
            //check for each token in the line except the last one
            curr_word = null; //before the loop, the form for word in "-1" place
            curr_index = ELEMENT_NOT_FOUND; //before the loop' the index for word in "-1" place
            for (String token: line_tokens) {
                prev_word = curr_word; //the form of the prev word
                curr_word = normalizeWord(token); //find the form for the current word

                /* if both words legal and both in the vocabulary, incease thier pair by 1*/
                prev_index = curr_index; //the index of the prev word
                if (curr_word != null) {
                    curr_index = findIndex(vocabulary, curr_word); //find the index of current word
                }
                else {curr_index = ELEMENT_NOT_FOUND;}

                if ((curr_index != ELEMENT_NOT_FOUND) && (prev_index != ELEMENT_NOT_FOUND)) {
                    counts[prev_index][curr_index] += 1; //increase the counter pf this pair by 1
                }
            }
        }

        // close the reading stream
        reader.close();
        return counts;
    }

    /*
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: fileName is a legal file path
     */
    public void saveModel(String fileName) throws IOException { // Question 3
        //write the voc_file according to template
        File vocFile = new File(fileName + VOC_FILE_SUFFIX); //the name of the file
        BufferedWriter vocWriter = new BufferedWriter(new FileWriter(vocFile)); //open the write stream
        vocWriter.write( mVocabulary.length +" " +"words");//write first line of the file: [voc_count] words
        vocWriter.newLine(); //go 1 line down
        for (int i = 0; i < mVocabulary.length; i++) {
            vocWriter.write( i+ ","+ mVocabulary[i]); //write line: [word_index],[word]
            vocWriter.newLine(); //go 1 line down
        }
        vocWriter.close(); //close the write stream

        //write the voc_file according to template
        File countsFile = new File(fileName + COUNTS_FILE_SUFFIX); //the name of the file
        BufferedWriter countsWriter = new BufferedWriter(new FileWriter(countsFile)); //open the write stream
        for (int i = 0; i < mBigramCounts.length; i++) {
            for (int j = 0; j < mBigramCounts[i].length; j++){
                if (mBigramCounts[i][j] > 0){
                    countsWriter.write( i+ ","+ j+ ":"+ mBigramCounts[i][j]); //write line: i,j:[pair_counts]
                    countsWriter.newLine(); //go 1 line down
                }
            }
        }
        countsWriter.close(); //close the write stream
    }

    /*
     * @pre: fileName is a legal file path
     */
    public void loadModel(String fileName) throws IOException { // Question 4
        //load the voc list from the voc file
        File vocFile = new File(fileName + VOC_FILE_SUFFIX); //the name of the file
        BufferedReader vocReader = new BufferedReader(new FileReader(vocFile)); //open the reading srteam
        String line = vocReader.readLine(); //read first line from the file: [voc_count] words
        String[] split_line = line.trim().split("\\s+"); //split the words from the line into an array
        int size_of_voc = Integer.parseInt(split_line[0]); //the amounts of voc in file
        mVocabulary = new String[size_of_voc]; //a new array in size of voc
        //load each line, and line is: [word_index],word
        while ((line = vocReader.readLine()) != null) {
            if (line.trim().isEmpty()) {
            //in case that the line is empty
                continue;
            }
            split_line = line.trim().split(",", 2); //split the word from it's index into an array
            mVocabulary[Integer.parseInt(split_line[0])] = split_line[1]; //load the word
        }
        vocReader.close(); //close the stream

        //load the counts list from the counts file
        File countsFile = new File(fileName + COUNTS_FILE_SUFFIX); //the name of the file
        BufferedReader countsReader = new BufferedReader(new FileReader(countsFile)); //open the reading srteam
        mBigramCounts = new int[size_of_voc][size_of_voc]; //a new squared 2-dim array in the size of voc
        //load each line, and line is: [first_word_index],[second_word_index]:[counts_of_pair]
        while ((line = countsReader.readLine()) != null) {
            if (line.trim().isEmpty()) {
            //in case that the line is empty
                continue;
            }
            split_line = line.trim().split(":"); //split the indexse from the counts into an array
            String[] split_index = (split_line[0]).trim().split(","); //split the 2 indexses
            int i = Integer.parseInt(split_index[0]);
            int j = Integer.parseInt(split_index[1]);
            mBigramCounts[i][j] = Integer.parseInt(split_line[1]); //load the pair
        }
        countsReader.close(); //close the stream
    }

    /*
     * @pre: sentence is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @pre: each two words in the sentence are separated with a single space
     * @post: if sentence is probable, according to the model, $ret = true, else, $ret = false
     */
    public boolean isLegalSentence(String sentence) { // Question 5
        if (sentence.trim().isEmpty()) {
            // if the sentance is "" so its legal
            return true;
        }
        String[] words = sentence.trim().split("\\s+"); //split the words from the sentence into an array
        int words_len = words.length; //the length of the words array
        //first we check if the special cases
        if (words_len == 1) {
            //in case there is only 1 word, we need to check if its in the voc (and thats the answer)
            return (getWordIndex(words[0]) != ELEMENT_NOT_FOUND);
        }

        //for each pair check if the pair exsist in mBigramCounts
        for(int i = 0; i < words_len -1; i++) {
            if (getBigramCount(words[i], words[i+1]) == 0) {
                /* the func getBigramCount returns 0 if: the count for the bigram <word1, word2> is 0,
                or one of the words does not exist in the vocabulary */
                return false; //sentance is not legal
            }
        }
        return true; //it's not false, so... the answer is true
    }

    ///////////////////////////////////////////////////////////////////////////
    // Queries on the model - already implemented for you.
    // They start working once Questions 1 - 2 are done.
    ///////////////////////////////////////////////////////////////////////////

    /*
     * @pre: word is in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = -1 if word is not in vocabulary, otherwise $ret = the index of word in vocabulary
     */
    public int getWordIndex(String word) {
        return findIndex(mVocabulary, word);
    }

    /*
     * @pre: word1, word2 are in lowercase
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the count for the bigram <word1, word2>. if one of the words does not
     * exist in the vocabulary, $ret = 0
     */
    public int getBigramCount(String word1, String word2) {
        int index1 = getWordIndex(word1);
        int index2 = getWordIndex(word2);
        if (index1 == ELEMENT_NOT_FOUND || index2 == ELEMENT_NOT_FOUND) {
            return 0;
        }
        return mBigramCounts[index1][index2];
    }

    /*
     * @pre: word is in lowercase, and is in mVocabulary
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = the word with the lowest vocabulary index that appears most frequently after word
     * (if a bigram starting with word was never seen, $ret will be null)
     */
    public String getMostFrequentProceeding(String word) {
        int[] row = mBigramCounts[getWordIndex(word)];
        int best = ELEMENT_NOT_FOUND;
        for (int i = 0; i < row.length; i++) {
            if (row[i] > 0 && (best == ELEMENT_NOT_FOUND || row[i] > row[best])) {
                best = i;
            }
        }
        return best == ELEMENT_NOT_FOUND ? null : mVocabulary[best];
    }

    /*
     * @pre: arr1.length = arr2.length
     * @post: if arr1 or arr2 are only filled with zeros, $ret = -1, otherwise calculates CosineSim
     */
    public static double calcCosineSim(int[] arr1, int[] arr2) {
        double dot = 0;
        double norm1 = 0;
        double norm2 = 0;
        for (int i = 0; i < arr1.length; i++) {
            dot += (double) arr1[i] * arr2[i];
            norm1 += (double) arr1[i] * arr1[i];
            norm2 += (double) arr2[i] * arr2[i];
        }
        if (norm1 == 0 || norm2 == 0) {
            return -1;
        }
        return dot / (Math.sqrt(norm1) * Math.sqrt(norm2));
    }

    /*
     * @pre: word is in vocabulary
     * @pre: the method initModel was called (the language model is initialized)
     * @post: $ret = w implies that w is the word with the largest cosineSimilarity(vector for word, vector for w)
     * among all the other words in vocabulary (the lowest index wins a tie)
     */
    public String getClosestWord(String word) {
        int wordIndex = getWordIndex(word);
        int best = ELEMENT_NOT_FOUND;
        double bestSim = 0;
        for (int i = 0; i < mVocabulary.length; i++) {
            if (i == wordIndex) {
                continue;
            }
            double sim = calcCosineSim(mBigramCounts[wordIndex], mBigramCounts[i]);
            if (best == ELEMENT_NOT_FOUND || sim > bestSim) {
                best = i;
                bestSim = sim;
            }
        }
        // A vocabulary with a single word: the closest word is the word itself
        return best == ELEMENT_NOT_FOUND ? word : mVocabulary[best];
    }
}
