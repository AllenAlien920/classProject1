import urllib.request
u='http://localhost:8080/api/exams'
resp=urllib.request.urlopen(u)
b=resp.read()
print(b[:800].hex())
print('\n---decoded---')
print(b.decode('utf-8'))
