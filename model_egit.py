import tensorflow as tf
from tensorflow.keras import layers, models
from google.colab import files

# 1. İnternetten hazır MNIST veri setini yükle ve [0, 1] aralığına normalize et
(x_train, y_train), (x_test, y_test) = tf.keras.datasets.mnist.load_data()
x_train = (x_train.astype("float32") / 255.0)[..., tf.newaxis]
x_test = (x_test.astype("float32") / 255.0)[..., tf.newaxis]

IMG_SIZE = 28
BATCH_SIZE = 64
NUM_CLASSES = 10

# 2. Hafif ve mobil uyumlu CNN modeli
model = models.Sequential([
    layers.Input(shape=(IMG_SIZE, IMG_SIZE, 1)),
    layers.Conv2D(32, (3, 3), activation="relu", padding="same"),
    layers.MaxPooling2D((2, 2)),
    layers.Conv2D(64, (3, 3), activation="relu", padding="same"),
    layers.MaxPooling2D((2, 2)),
    layers.Flatten(),
    layers.Dense(128, activation="relu"),
    layers.Dropout(0.25),
    layers.Dense(NUM_CLASSES, activation="softmax")
])

model.compile(
    optimizer="adam",
    loss="sparse_categorical_crossentropy",
    metrics=["accuracy"]
)

model.fit(
    x_train,
    y_train,
    validation_data=(x_test, y_test),
    epochs=5,
    batch_size=BATCH_SIZE
)

_, val_acc = model.evaluate(x_test, y_test, verbose=0)
print(f"Test Doğruluğu: {val_acc:.4f}")

# 3. TFLite formatına dönüştür ve indir
converter = tf.lite.TFLiteConverter.from_keras_model(model)
converter.optimizations = [tf.lite.Optimize.DEFAULT]
tflite_model = converter.convert()

with open("math_symbol_classifier.tflite", "wb") as f:
    f.write(tflite_model)

files.download("math_symbol_classifier.tflite")