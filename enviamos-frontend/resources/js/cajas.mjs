import Envios from "./envios.mjs"

export default class Cajas {
  static #table
  static #modal
  static #currentOption
  static #form
  static #tiposEstados = []
  static #customers
  constructor() {
    throw new Error('No requiere instancias, todos los métodos son estáticos. Use Cajas.init()')
  }

  static async init() {
    Cajas.#tiposEstados = (await Helpers.fetchJSON(`${urlAPI}/envio/estados`)).data
    try {
      Cajas.#form = await Helpers.fetchText('./resources/html/cajas.html')

      //acceder a la informacion de clientes
      let response = await Helpers.fetchJSON(`${urlAPI}/cliente`)
      if (response.message != 'ok') {
        throw new Exception(response) //JS no cuenta con una clase Exception
      }
      //Crear las opciones para un select de clientes
      Cajas.#customers = Helpers.toOptionList({
        items: response.data,
        value: 'id',
        text: 'nombre',
        firstOption: 'Seleccione cliente',
      })

      response = await Helpers.fetchJSON(`${urlAPI}/caja`)
      if (response.message != 'ok') {
        throw new Error(response.message)
      }

      // agregar al <main> de index.html la capa que contendrá la tabla
      document.querySelector('main').innerHTML = `
        <div class="p-2 w-full">
            <div id="table-container" class="m-2"></div>
        </dv>`

      Cajas.#table = new Tabulator('#table-container', {
        height: tableHeight, // establecer la altura para habilitar el DOM virtual y mejorar la velocidad de procesamiento
        data: response.data,
        layout: 'fitDataTable', // ajustar columnas al ancho disponible. También fitData|fitDataFill|fitDataStretch|fitDataTable|fitColumns
        columns: [
          // definir las columnas de la tabla, para tipos datetime se utiliza formatDateTime definido en index.mjs
          { formatter: editRowButton, width: 40, hozAlign: 'center', cellClick: Cajas.#editRowClick },
          { formatter: deleteRowButton, width: 40, hozAlign: 'center', cellClick: Cajas.#deleteRowClick },
          { title: 'Guia', field: 'nroGuia', hozAlign: 'center', width: 90 },
          { title: 'Remitente', field: 'remitente.nombre', width: 200 },
          { title: 'Destinatario', field: 'destinatario.nombre', width: 200 },
          { title: 'Contenido', field: 'contenido', width: 150 },
          {
            title: 'Valor',
            field: 'valorDeclarado',
            hozAlign: 'right',
            width: 90,
            formatter: 'money',
            formatterParams: { precision: 0 },
          },
          { title: 'Peso', field: 'peso', width: 100 },
          {
            title: 'Costo',
            field: 'costo',
            hozAlign: 'right',
            width: 90,
            formatter: 'money',
            formatterParams: { precision: 0 },
          },
          { title: 'Vol.m³', field: 'volumen', hozAlign: 'center', width: 90 },
          { title: 'Frágil', field: 'fragil', hozAlign: 'center', formatter: 'tickCross', width: 100 },
          {
            title: 'Estado Actual',
            field: 'estados',
            formatter: function (cell) {
              const lista = cell.getValue() //Obtener lista completa de la celda
              const ultimo = lista[lista.length - 1]
              const estado = Cajas.#tiposEstados.find(item => item.key === ultimo.estado)
              return `${estado.value}, ${DateTime.fromISO(ultimo.fechaHora).toFormat('yyyy-MM-dd hh:mm')}`
            },
          },
        ],
        responsiveLayout: false, // activado el scroll horizontal, también: ['hide'|true|false]
        columnDefaults: {
          tooltip: true, //show tool tips on cells
        },
        // mostrar al final de la tabla un botón para agregar registros
        footerElement: `<div class='container-fluid d-flex justify-content-end p-0'>${addRowButton}</div>`,
      })
      Cajas.#table.on('tableBuilt', () => document.querySelector('#add-row').addEventListener('click', Cajas.#addRow))
    } catch (e) {
      Toast.show({ title: 'Cajas', message: 'Falló la carga de la información', mode: 'danger', error: e })
    }

    return this
  }

  static async #add() {
    try {
      //Verificar si los datos cumplen con las restricciones indicaddas en el formulario HTML
      if (!Helpers.okForm('#form-cajas', Cajas.#otherValidations)) {
        return
      }
      //obtener del formulario el objeto con los datos que se envian a la solicitud post
      const body = Cajas.#getFormData()

      //enviar la solicitud de creación con los objetos del formulario 
      let response = await Helpers.fetchJSON(`${urlAPI}/caja`, {
        method: 'POST',
        body,
      })
      if (response.message === 'ok') {
        Cajas.#table.addRow(response.data) //agregar caja a la tabla
        Cajas.#modal.remove()
        Toast.show({ message: 'Agregado exitosamente' })
      } else {
        Toast.show({ message: 'No se pudo agregar el registro', mode: 'danger', error: response })
      }
    } catch (e) {
      Toast.show({ message: 'Falló la operacion de creacion del registro', mode: 'danger', error: e })
    }
  }

  static async #edit(cell) {
    try {
      //Verificar si los datos cumplen con las restricciones indicaddas en el formulario HTML
      if (!Helpers.okForm('#form-cajas', Cajas.#otherValidations)) {
        return
      }
      //obtener del formulario el objeto con los datos que se envian a la solicitud PATCH
      const body = Cajas.#getFormData()

      //configurar la url para enviar la solicitud PATCH
      const url = `${urlAPI}/caja/${cell.getRow().getData().nroGuia}`

      //intentar enviar la solicitud de actualizacion
      let response = await Helpers.fetchJSON(url, {
        method: 'PATCH',
        body,
      })
      if (response.message === 'ok') {
        Toast.show({ message: 'Caja actualizada exitosamente' })
        cell.getRow().update(response.data)
        Cajas.#modal.remove()
      } else {
        Toast.show({ message: 'No se pudo actualizar la caja', mode: 'danger', error: response })
      }
    } catch (e) {
      Toast.show({ message: 'Problemas al actualizar la caja', mode: 'danger', error: e })
    }
  }

  static async #delete(cell) {
    try {
      const url = `${urlAPI}/caja/${cell.getRow().getData().nroGuia}`

      // enviar la solicitud de eliminacion
      let response = await Helpers.fetchJSON(url, {
        method: 'DELETE',
      })
      if (response.message === 'ok') {
        Toast.show({ message: 'Caja eliminada exitosamente' })
        cell.getRow().delete()
        Cajas.#modal.close()
      } else {
        Toast.show({ message: 'No se pudo eliminar la caja', mode: 'danger', error: response })
      }
    } catch (e) {
      Toast.show({ message: 'Problemas al eliminar la caja', mode: 'danger', error: e })
    }
  }

  static async #addRow() {
    Cajas.#currentOption = 'add'
    Cajas.#modal = new Modal({
      classes: 'col-12 col-sm-10 col-md-9 col-lg-8 col-xl-7',
      title: `<h5>Ingreso de cajas</h5>`,
      content: Cajas.#form,
      buttons: [
        { caption: addButton, classes: 'btn btn-primary me-2', action: () => Cajas.#add() },
        { caption: cancelButton, classes: 'btn btn-secondary', action: () => Cajas.#modal.close() },
      ],
      doSomething: Cajas.#displayDataOnForm,
    })
    Cajas.#modal.show()
  }

  static #editRowClick = async (e, cell) => {
    Cajas.#currentOption = 'edit'

    Cajas.#modal = new Modal({
      classes: 'col-12 col-sm-10 col-md-0 col-lg-8 col-xl-7',
      title: `<h5>Actualización de cajas</h5>`,
      content: Cajas.#form,
      buttons: [
        { caption: editButton, classes: 'btn btn-primary me-2', action: () => Cajas.#edit(cell) },
        { caption: cancelButton, classes: 'btn btn-secondary', action: () => Cajas.#modal.close() },
      ],
      doSomething: idModal => Cajas.#displayDataOnForm(idModal, cell.getRow().getData()),
    })
    Cajas.#modal.show()
  }

  static #deleteRowClick = async (e, cell) => {
    Cajas.#currentOption = 'delete'

    Cajas.#modal = new Modal({
      classes: 'col-12 col-sm-10 col-md-0 col-lg-8 col-xl-7',
      title: `<h5>Eliminación de cajas</h5>`,
      content: `<span class="text-back dark:text-gray-300">
                  Confirme la eliminacion de la caja:<br>
                  ${cell.getRow().getData().nroGuia} - ${cell.getRow().getData().contenido}<br>
                  Remitente: ${cell.getRow().getData().remitente.nombre}<br>
                  Destinatario: ${cell.getRow().getData().destinatario.nombre}<br>
                  Dirección: ${cell.getRow().getData().destinatario.direccion}<br>
                  Ciudad: ${cell.getRow().getData().destinatario.ciudad}<br>
                  </span>`,
      buttons: [
        { caption: deleteButton, classes: 'btn btn-primary me-2', action: () => Cajas.#delete(cell) },
        { caption: cancelButton, classes: 'btn btn-secondary', action: () => Cajas.#modal.close() },
      ],
    })
    Cajas.#modal.show()
  }
  static #displayDataOnForm(idModal, rowData) {
    //referenciar el select "remitente"
    const selectRemitente = document.querySelector(`#${idModal} #remitente`)
    //asignar la lista de opciones al select "cliente" de cajas.html
    selectRemitente.innerHTML = Cajas.#customers

    const selectDestinatario = document.querySelector(`#${idModal} #destinatario`)
    selectDestinatario.innerHTML = Cajas.#customers

    if (Cajas.#currentOption === 'edit') {
      //Mostrar los datos de la fila actual en el formulario html
      document.querySelector(`#${idModal} #nroGuia`).value = rowData.nroGuia
      document.querySelector(`#${idModal} #fragil`).checked = rowData.fragil
      document.querySelector(`#${idModal} #contenido`).value = rowData.contenido
      document.querySelector(`#${idModal} #alto`).value = rowData.alto
      document.querySelector(`#${idModal} #largo`).value = rowData.largo
      document.querySelector(`#${idModal} #ancho`).value = rowData.ancho
      document.querySelector(`#${idModal} #peso`).value = rowData.peso
      document.querySelector(`#${idModal} #valorDeclarado`).value = rowData.valorDeclarado
      selectRemitente.value = rowData.remitente.id
      selectDestinatario.value = rowData.destinatario.id
    }
  }
  static #getFormData() {
    //recuerde utilizar parseInt(), parseFloat() o Number() cuando sea necesario
    return {
      nroGuia: document.querySelector(`#${Cajas.#modal.id} #nroGuia`).value,
      fragil: document.querySelector(`#${Cajas.#modal.id} #fragil`).checked,
      remitente: document.querySelector(`#${Cajas.#modal.id} #remitente`).value,
      destinatario: document.querySelector(`#${Cajas.#modal.id} #destinatario`).value,
      contenido: document.querySelector(`#${Cajas.#modal.id} #contenido`).value,
      ancho: parseFloat(document.querySelector(`#${Cajas.#modal.id} #ancho`).value),
      alto: parseFloat(document.querySelector(`#${Cajas.#modal.id} #alto`).value),
      largo: parseFloat(document.querySelector(`#${Cajas.#modal.id} #largo`).value),
      peso: parseFloat(document.querySelector(`#${Cajas.#modal.id} #peso`).value),
      valorDeclarado: parseFloat(document.querySelector(`#${Cajas.#modal.id} #valorDeclarado`).value),
    }
  }
  static #otherValidations() {
    //Referenciar los elementos <select> remitente y destinatario
    const remitente = document.querySelector(`#${Cajas.#modal.id} #remitente`)
    const destinatario = document.querySelector(`#${Cajas.#modal.id} #destinatario`)

    if (!remitente.value) {
      Toast.show({ message: 'Falta seleccionar un remitente', mode: 'warning' })
      return false
    }
    if (!destinatario.value) {
      Toast.show({ message: 'Falta seleccionar un destinatario', mode: 'warning' })
      return false
    }
    if (remitente.value === destinatario.value) {
      Toast.show({ message: 'El destinatario debe ser distinto al remitente', mode: 'warning' })
      return false
    }
    return true
  }
}
