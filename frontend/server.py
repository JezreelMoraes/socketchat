from os import kill
from signal import SIGTERM
from subprocess import check_output

from flask import Flask, render_template
from livereload import Server

app = Flask(__name__)


@app.route('/')
def index():
    return render_template('login.html')


@app.route('/chat')
def chat():
    return render_template('chat.html')


def kill_port(port):
    try:
        result = check_output(f'netstat -ano | findstr :{port}', shell=True).decode()
        for line in result.strip().split('\n'):
            pid = line.strip().split()[-1]
            kill(int(pid), SIGTERM)
            print(f'Processo {pid} na porta {port} encerrado.')
    except Exception:
        pass


if __name__ == '__main__':
    kill_port(3000)

    server = Server(app.wsgi_app)
    server.watch('static/')
    server.watch('templates/', ignore=lambda p: False)
    server.serve(port=3000, debug=True)
