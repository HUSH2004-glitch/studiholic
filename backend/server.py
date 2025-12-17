import os
from flask import Flask, request, jsonify
import pdfplumber
from sumy.parsers.plaintext import PlaintextParser
from sumy.nlp.tokenizers import Tokenizer
from sumy.summarizers.lsa import LsaSummarizer
from sumy.summarizers.lex_rank import LexRankSummarizer
import nltk

# Download necessary NLTK data for Sumy (if not present)
try:
    nltk.data.find('tokenizers/punkt')
except LookupError:
    nltk.download('punkt')

app = Flask(__name__)

# ==================================================================================
# STUDIHOLIC BACKEND
# "Simplify Summarize Succeed"
#
# This backend connects to the Kotlin Android Frontend via HTTP.
# It handles PDF text extraction and Summarization logic using 'sumy'.
# ==================================================================================

def extract_text_from_pdf(file_storage):
    """
    Helper function to extract text from a specific PDF file.
    Uses pdfplumber to iterate through pages and scrape text.
    """
    text = ""
    try:
        with pdfplumber.open(file_storage) as pdf:
            for page in pdf.pages:
                extracted = page.extract_text()
                if extracted:
                    text += extracted + "\n"
    except Exception as e:
        print(f"Error reading PDF: {e}")
        return None
    return text

@app.route('/')
def home():
    """
    Simple Health Check to ensure server is running.
    android app can ping this to verify connection.
    """
    return "Studiholic Backend is Running. Simplify Summarize Succeed."

# ----------------------------------------------------------------------------------
# 1. SUMMARIZATION ENDPOINT
# ----------------------------------------------------------------------------------
@app.route('/summarize', methods=['POST'])
def summarize():
    """
    Endpoint for 'Quick Summary'.
    frontend sends a 'file' (PDF) or 'text' (Raw String).
    backend processes it and returns key 3-5 sentences.
    """
    if 'file' not in request.files and 'text' not in request.form:
        return jsonify({"error": "No file or text part"}), 400

    text_to_process = ""

    # Check if a file was uploaded
    if 'file' in request.files:
        file = request.files['file']
        if file.filename == '':
            return jsonify({"error": "No selected file"}), 400
        if file:
            text_to_process = extract_text_from_pdf(file)
    
    # Check if raw text was sent
    elif 'text' in request.form:
        text_to_process = request.form['text']

    if not text_to_process or not text_to_process.strip():
        return jsonify({"error": "Could not extract text or text is empty"}), 400

    # SUMMARIZATION LOGIC
    # We use LSA (Latent Semantic Analysis) for a concise summary.
    # It analyzes relationships between a set of documents and the terms they contain.
    parser = PlaintextParser.from_string(text_to_process, Tokenizer("english"))
    summarizer = LsaSummarizer()
    
    # Get 3 sentences for a quick summary
    summary_sentences = summarizer(parser.document, 3) 
    
    # Refined Output: Join sentences cleanly
    summary_text = " ".join([str(s) for s in summary_sentences])

    return jsonify({
        "status": "success",
        "type": "summary",
        "result": summary_text
    })

# ----------------------------------------------------------------------------------
# 2. EXPLANATION ENDPOINT
# ----------------------------------------------------------------------------------
@app.route('/explain', methods=['POST'])
def explain():
    """
    Endpoint for 'Detailed Explanation'.
    This uses a different algorithm (LexRank) and returns a larger volume of sentences
    to provide a 'Deep Dive' or 'Explanation' of the content.
    """
    if 'file' not in request.files and 'text' not in request.form:
        return jsonify({"error": "No file or text part"}), 400

    text_to_process = ""

    if 'file' in request.files:
        file = request.files['file']
        if file:
            text_to_process = extract_text_from_pdf(file)
    elif 'text' in request.form:
        text_to_process = request.form['text']

    if not text_to_process:
        return jsonify({"error": "No text found"}), 400

    # EXPLANATION LOGIC
    # We use LexRank here. It works like PageRank but for sentences.
    # It identifies the most 'central' sentences in the text structure.
    # We ask for MORE sentences (e.g., 7) to act as an explanation/key-points list.
    parser = PlaintextParser.from_string(text_to_process, Tokenizer("english"))
    summarizer = LexRankSummarizer()
    
    explanation_sentences = summarizer(parser.document, 10) # Get top 10 sentences
    
    # Format as bullet points for the 'Explanation' effect
    explanation_text = "\n".join([f"• {str(s)}" for s in explanation_sentences])

    return jsonify({
        "status": "success",
        "type": "explanation",
        "result": explanation_text
    })

if __name__ == '__main__':
    # Run on 0.0.0.0 to make it accessible to other devices/emulator on the network
    # Port 5000 is standard for Flask
    app.run(host='0.0.0.0', port=5000, debug=True)
