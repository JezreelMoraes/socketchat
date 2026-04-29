from flask import Flask, render_template
from livereload import Server

app = Flask(__name__)

@app.route('/')
def index():
    return render_template('home.html')

@app.route('/chat')
def chat():
    return render_template('chat.html')


if __name__ == '__main__':
    server = Server(app.wsgi_app)
    server.watch('static/')
    server.watch('templates/')
    server.serve(port=3000)